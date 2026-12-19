package com.photostudio.service.impl;

import com.photostudio.dao.BookingDao;
import com.photostudio.dao.EquipmentDao;
import com.photostudio.dao.HallDao;
import com.photostudio.dao.PaymentDao;
import com.photostudio.dto.AvailabilityDto;
import com.photostudio.dto.BookingDto;
import com.photostudio.dto.BookingFilter;
import com.photostudio.dto.BookingItemDto;
import com.photostudio.dto.BookingRequest;
import com.photostudio.dto.BookingSummaryDto;
import com.photostudio.dto.ItemRequest;
import com.photostudio.dto.PageResult;
import com.photostudio.dto.PaymentDto;
import com.photostudio.dto.QuoteDto;
import com.photostudio.dto.ReportTable;
import com.photostudio.dto.UserDto;
import com.photostudio.exception.BookingConflictException;
import com.photostudio.exception.ConflictException;
import com.photostudio.exception.EntityNotFoundException;
import com.photostudio.exception.InvalidStatusTransitionException;
import com.photostudio.exception.ValidationException;
import com.photostudio.model.Booking;
import com.photostudio.model.BookingItem;
import com.photostudio.model.BookingItemDetail;
import com.photostudio.model.BookingRow;
import com.photostudio.model.BookingStatus;
import com.photostudio.model.Equipment;
import com.photostudio.model.Hall;
import com.photostudio.model.Payment;
import com.photostudio.model.Role;
import com.photostudio.model.TimeSlot;
import com.photostudio.service.BookingService;
import com.photostudio.service.BookingSettings;
import com.photostudio.util.Validator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class BookingServiceImpl implements BookingService {

    private static final Logger LOG = Logger.getLogger(BookingServiceImpl.class.getName());

    private static final int MAX_ITEM_QUANTITY = 100;
    private static final int MAX_AVAILABILITY_DAYS = 62;
    private static final int MAX_PAGE_SIZE = 100;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal MIN_PAYMENT = new BigDecimal("0.01");
    private static final String STATUS_CHANGED = "Статус брони уже изменился, обновите страницу";
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final BookingDao bookingDao;
    private final HallDao hallDao;
    private final EquipmentDao equipmentDao;
    private final PaymentDao paymentDao;
    private final BookingSettings settings;

    public BookingServiceImpl(BookingDao bookingDao, HallDao hallDao, EquipmentDao equipmentDao,
                              PaymentDao paymentDao, BookingSettings settings) {
        this.bookingDao = bookingDao;
        this.hallDao = hallDao;
        this.equipmentDao = equipmentDao;
        this.paymentDao = paymentDao;
        this.settings = settings;
    }

    /** Результат проверки и расчёта: всё, что нужно для создания брони. */
    private record Line(Equipment equipment, int quantity) {
    }

    private record Prepared(Hall hall, LocalDateTime start, LocalDateTime end, long hours, List<Line> lines,
                            BigDecimal hallCost, BigDecimal equipmentCost, BigDecimal total,
                            BigDecimal prepayment) {
    }

    @Override
    public QuoteDto quote(BookingRequest request) {
        Prepared p = prepare(request);
        return new QuoteDto(p.hours(), p.hallCost(), p.equipmentCost(), p.total(), p.prepayment(),
                settings.prepaymentPercent());
    }

    @Override
    public BookingDto create(UserDto actor, BookingRequest request) {
        Prepared p = prepare(request);
        Booking booking = new Booking(null, actor.id(), p.hall().id(), p.start(), p.end(),
                BookingStatus.PENDING_PAYMENT, p.total(), p.prepayment(), null);
        List<BookingItem> items = p.lines().stream()
                .map(line -> new BookingItem(line.equipment().id(), line.quantity()))
                .toList();
        Booking saved = bookingDao.create(booking, items);
        LOG.info("Создана бронь id=" + saved.id() + " пользователем id=" + actor.id());
        return toDto(saved, p.hall().name());
    }

    @Override
    public BookingDto get(long id, UserDto actor) {
        return toDto(loadVisible(id, actor));
    }

    @Override
    public AvailabilityDto getAvailability(long hallId, LocalDate from, LocalDate to) {
        hallDao.findById(hallId).orElseThrow(() -> new EntityNotFoundException("Зал", hallId));
        if (from == null || to == null) {
            throw new ValidationException("Укажите параметры from и to в формате ГГГГ-ММ-ДД");
        }
        if (to.isBefore(from)) {
            throw new ValidationException("Дата to не может быть раньше from");
        }
        if (ChronoUnit.DAYS.between(from, to) > MAX_AVAILABILITY_DAYS) {
            throw new ValidationException("Период не может быть длиннее " + MAX_AVAILABILITY_DAYS + " дней");
        }
        List<TimeSlot> busy = bookingDao.findBusySlots(hallId, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        return new AvailabilityDto(settings.workStart().toString(), settings.workEnd().toString(), busy);
    }

    @Override
    public BookingDto pay(long id, UserDto actor) {
        Booking booking = loadVisible(id, actor);
        requireTransition(booking, BookingStatus.CONFIRMED);
        if (!booking.startTime().isAfter(LocalDateTime.now())) {
            throw new InvalidStatusTransitionException("Время брони уже наступило, оплатить её нельзя");
        }
        // Статус и платёж меняются в одной транзакции; false означает, что бронь успели изменить
        if (!bookingDao.confirmWithPayment(id, booking.prepaymentAmount())) {
            throw new ConflictException(STATUS_CHANGED);
        }
        LOG.info("Бронь id=" + id + " оплачена, сумма " + booking.prepaymentAmount());
        return reload(id);
    }

    @Override
    public BookingDto cancel(long id, UserDto actor) {
        Booking booking = loadVisible(id, actor);
        requireTransition(booking, BookingStatus.CANCELLED);
        if (booking.status() == BookingStatus.CONFIRMED && !booking.startTime().isAfter(LocalDateTime.now())) {
            throw new InvalidStatusTransitionException("Подтверждённую бронь можно отменить только до её начала");
        }
        return changeStatus(booking, BookingStatus.CANCELLED);
    }

    @Override
    public BookingDto complete(long id, UserDto actor) {
        Booking booking = loadVisible(id, actor);
        requireTransition(booking, BookingStatus.COMPLETED);
        if (booking.startTime().isAfter(LocalDateTime.now())) {
            throw new InvalidStatusTransitionException("Завершить можно только уже начавшуюся бронь");
        }
        return changeStatus(booking, BookingStatus.COMPLETED);
    }

    @Override
    public PageResult<BookingSummaryDto> searchMine(UserDto actor, BookingFilter filter) {
        return search(filter.withUserId(actor.id()));
    }

    @Override
    public PageResult<BookingSummaryDto> searchAll(BookingFilter filter) {
        return search(filter);
    }

    @Override
    public ReportTable receipt(long id, UserDto actor) {
        BookingRow bookingRow = bookingDao.findRowById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь", id));
        Booking booking = bookingRow.booking();
        checkVisible(booking, actor);
        Hall hall = hallDao.findById(booking.hallId())
                .orElseThrow(() -> new EntityNotFoundException("Зал", booking.hallId()));

        long hours = Duration.between(booking.startTime(), booking.endTime()).toHours();
        List<List<Object>> rows = new ArrayList<>();
        rows.add(receiptLine("Аренда зала «" + bookingRow.hallName() + "»", 1, hall.pricePerHour(), hours));
        for (BookingItemDetail item : bookingDao.findItems(id)) {
            rows.add(receiptLine(item.equipmentName(), item.quantity(), item.pricePerHour(), hours));
        }
        BigDecimal paid = paymentDao.findByBookingId(id).stream()
                .map(Payment::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal balance = booking.totalPrice().subtract(paid).max(BigDecimal.ZERO);
        rows.add(ReportTable.row("Итого", "", "", "", booking.totalPrice()));
        rows.add(ReportTable.row("Предоплата по условиям брони", "", "", "", booking.prepaymentAmount()));
        rows.add(ReportTable.row("Оплачено", "", "", "", paid));
        rows.add(ReportTable.row("Остаток к оплате в студии", "", "", "", balance));

        List<List<Object>> preamble = List.of(
                ReportTable.row("Клиент", bookingRow.clientName()),
                ReportTable.row("Email", bookingRow.clientEmail()),
                ReportTable.row("Зал", bookingRow.hallName()),
                ReportTable.row("Начало", DATE_TIME.format(booking.startTime())),
                ReportTable.row("Окончание", DATE_TIME.format(booking.endTime())),
                ReportTable.row("Статус", booking.status().label()));
        return new ReportTable("receipt-" + id + ".csv", "Чек бронирования № " + id, preamble,
                List.of("Позиция", "Количество", "Цена за час", "Часы", "Сумма"), rows);
    }

    private static List<Object> receiptLine(String name, int quantity, BigDecimal pricePerHour, long hours) {
        BigDecimal sum = pricePerHour.multiply(BigDecimal.valueOf((long) quantity * hours))
                .setScale(2, RoundingMode.HALF_UP);
        return ReportTable.row(name, quantity, pricePerHour, hours, sum);
    }

    private PageResult<BookingSummaryDto> search(BookingFilter filter) {
        validateFilter(filter);
        List<BookingSummaryDto> items = bookingDao.search(filter).stream()
                .map(BookingServiceImpl::toSummary)
                .toList();
        return new PageResult<>(items, bookingDao.count(filter), filter.page(), filter.size());
    }

    private static void validateFilter(BookingFilter filter) {
        if (filter.size() > MAX_PAGE_SIZE) {
            throw new ValidationException("Размер страницы не может быть больше " + MAX_PAGE_SIZE);
        }
        if (filter.query() != null && filter.query().length() > 100) {
            throw new ValidationException("Строка поиска слишком длинная");
        }
        if (filter.from() != null && filter.to() != null && filter.to().isBefore(filter.from())) {
            throw new ValidationException("Дата «по» не может быть раньше даты «с»");
        }
    }

    /** Находит бронь; клиенту чужая бронь «не видна» и выглядит как несуществующая. */
    private Booking loadVisible(long id, UserDto actor) {
        Booking booking = bookingDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь", id));
        checkVisible(booking, actor);
        return booking;
    }

    private static void checkVisible(Booking booking, UserDto actor) {
        if (actor.role() == Role.CLIENT && booking.userId() != actor.id()) {
            throw new EntityNotFoundException("Бронь", booking.id());
        }
    }

    private static void requireTransition(Booking booking, BookingStatus next) {
        if (!booking.status().canTransitionTo(next)) {
            throw new InvalidStatusTransitionException("Бронь в статусе «" + booking.status().label()
                    + "» не может стать «" + next.label() + "»");
        }
    }

    private BookingDto changeStatus(Booking booking, BookingStatus next) {
        if (!bookingDao.updateStatus(booking.id(), booking.status(), next)) {
            throw new ConflictException(STATUS_CHANGED);
        }
        LOG.info("Бронь id=" + booking.id() + ": " + booking.status() + " → " + next);
        return reload(booking.id());
    }

    private BookingDto reload(long id) {
        Booking updated = bookingDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Бронь", id));
        return toDto(updated);
    }

    private Prepared prepare(BookingRequest request) {
        long hallId = Validator.requireId(request.hallId(), "Зал");
        Hall hall = hallDao.findById(hallId).orElseThrow(() -> new EntityNotFoundException("Зал", hallId));
        if (!hall.active()) {
            throw new ValidationException("Этот зал временно недоступен для бронирования");
        }

        LocalDateTime start = request.start();
        LocalDateTime end = request.end();
        validateInterval(start, end);

        if (bookingDao.existsOverlap(hallId, start, end)) {
            throw new BookingConflictException("Зал уже занят в выбранное время");
        }
        List<Line> lines = resolveEquipment(request.items(), hall, start, end);

        long hours = Duration.between(start, end).toHours();
        BigDecimal hoursValue = BigDecimal.valueOf(hours);
        BigDecimal hallCost = hall.pricePerHour().multiply(hoursValue);
        BigDecimal equipmentCost = lines.stream()
                .map(line -> line.equipment().pricePerHour()
                        .multiply(BigDecimal.valueOf(line.quantity()))
                        .multiply(hoursValue))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = hallCost.add(equipmentCost);
        // Предоплата не может быть нулевой: платёж в БД должен быть строго положительным
        BigDecimal prepayment = total.multiply(BigDecimal.valueOf(settings.prepaymentPercent()))
                .divide(HUNDRED, 2, RoundingMode.HALF_UP)
                .max(MIN_PAYMENT);
        return new Prepared(hall, start, end, hours, lines, hallCost, equipmentCost, total, prepayment);
    }

    private void validateInterval(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new ValidationException("Укажите время начала и окончания брони");
        }
        if (!isWholeHour(start) || !isWholeHour(end)) {
            throw new ValidationException("Время брони должно быть кратно часу, например 10:00–12:00");
        }
        if (!end.isAfter(start)) {
            throw new ValidationException("Время окончания должно быть позже начала");
        }
        if (!start.toLocalDate().equals(end.toLocalDate())) {
            throw new ValidationException("Бронь должна начинаться и заканчиваться в один день");
        }
        if (start.toLocalTime().isBefore(settings.workStart()) || end.toLocalTime().isAfter(settings.workEnd())) {
            throw new ValidationException("Студия работает с " + settings.workStart()
                    + " до " + settings.workEnd());
        }
        if (!start.isAfter(LocalDateTime.now())) {
            throw new ValidationException("Нельзя бронировать время в прошлом");
        }
    }

    private static boolean isWholeHour(LocalDateTime time) {
        LocalTime t = time.toLocalTime();
        return t.getMinute() == 0 && t.getSecond() == 0 && t.getNano() == 0;
    }

    private List<Line> resolveEquipment(List<ItemRequest> items, Hall hall, LocalDateTime start, LocalDateTime end) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        // Повторы одного оборудования в запросе складываются
        Map<Long, Integer> requested = new LinkedHashMap<>();
        for (ItemRequest item : items) {
            if (item == null) {
                throw new ValidationException("Некорректный элемент списка оборудования");
            }
            long equipmentId = Validator.requireId(item.equipmentId(), "Оборудование");
            int quantity = Validator.requireInRange(item.quantity(), "Количество оборудования",
                    1, MAX_ITEM_QUANTITY);
            requested.merge(equipmentId, quantity, Integer::sum);
        }

        List<Line> lines = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : requested.entrySet()) {
            Equipment equipment = equipmentDao.findById(entry.getKey())
                    .orElseThrow(() -> new ValidationException(
                            "Оборудование с id=" + entry.getKey() + " не найдено"));
            if (!equipment.active() || equipment.locationId() != hall.locationId()) {
                throw new ValidationException("Оборудование «" + equipment.name()
                        + "» недоступно в выбранном зале");
            }
            int free = equipment.totalQuantity() - equipmentDao.countReserved(equipment.id(), start, end);
            if (entry.getValue() > free) {
                throw new BookingConflictException("Оборудования «" + equipment.name()
                        + "» на это время доступно только " + Math.max(free, 0) + " шт.");
            }
            lines.add(new Line(equipment, entry.getValue()));
        }
        return lines;
    }

    private BookingDto toDto(Booking booking) {
        String hallName = hallDao.findById(booking.hallId()).map(Hall::name).orElse("—");
        return toDto(booking, hallName);
    }

    private BookingDto toDto(Booking booking, String hallName) {
        List<BookingItemDto> items = bookingDao.findItems(booking.id()).stream()
                .map(item -> new BookingItemDto(item.equipmentId(), item.equipmentName(),
                        item.pricePerHour(), item.quantity()))
                .toList();
        List<PaymentDto> payments = paymentDao.findByBookingId(booking.id()).stream()
                .map(payment -> new PaymentDto(payment.id(), payment.amount(), payment.paidAt()))
                .toList();
        return new BookingDto(booking.id(), booking.userId(), booking.hallId(), hallName,
                booking.startTime(), booking.endTime(), booking.status(), booking.totalPrice(),
                booking.prepaymentAmount(), booking.createdAt(), items, payments);
    }

    private static BookingSummaryDto toSummary(BookingRow row) {
        Booking b = row.booking();
        return new BookingSummaryDto(b.id(), b.userId(), row.clientName(), row.clientEmail(),
                b.hallId(), row.hallName(), b.startTime(), b.endTime(), b.status(),
                b.totalPrice(), b.prepaymentAmount(), b.createdAt());
    }
}