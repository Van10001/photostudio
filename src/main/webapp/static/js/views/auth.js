import {el, field, toast} from '../dom.js';
import {session} from '../session.js';

function goAfterLogin() {
    const target = session.returnTo || '#/';
    session.returnTo = null;
    location.hash = target;
}


export async function loginView() {
    if (session.user) {
        return el('div', {class: 'card narrow'}, `Вы уже вошли как ${session.user.fullName}.`);
    }
    const email = el('input', {type: 'email', required: true, autocomplete: 'username', maxlength: 100});
    const password = el('input', {type: 'password', required: true, autocomplete: 'current-password'});
    const error = el('div', {class: 'alert alert-error', hidden: true});
    const submit = el('button', {class: 'btn btn-primary', type: 'submit'}, 'Войти');

    return el('form', {
            class: 'card form narrow',
            onsubmit: async (event) => {
                event.preventDefault();
                error.hidden = true;
                submit.disabled = true;
                try {
                    await session.login(email.value.trim(), password.value);
                    toast('Вы вошли в систему', 'success');
                    goAfterLogin();
                } catch (e) {
                    error.textContent = e.message;
                    error.hidden = false;
                } finally {
                    submit.disabled = false;
                }
            },
        },
        el('h2', {}, 'Вход'),
        field('Email', email),
        field('Пароль', password),
        error,
        submit,
        el('p', {class: 'muted'}, 'Нет аккаунта? ', el('a', {href: '#/register'}, 'Зарегистрироваться')));
}

export async function registerView() {
    if (session.user) {
        return el('div', {class: 'card narrow'}, `Вы уже вошли как ${session.user.fullName}.`);
    }
    const email = el('input', {type: 'email', required: true, autocomplete: 'username', maxlength: 100});
    const fullName = el('input', {type: 'text', required: true, autocomplete: 'name', maxlength: 100});
    const phone = el('input', {type: 'tel', autocomplete: 'tel', maxlength: 20, placeholder: '+375 29 123-45-67'});
    const password = el('input', {type: 'password', required: true, autocomplete: 'new-password', minlength: 8, maxlength: 100});
    const error = el('div', {class: 'alert alert-error', hidden: true});
    const submit = el('button', {class: 'btn btn-primary', type: 'submit'}, 'Зарегистрироваться');

    return el('form', {
            class: 'card form narrow',
            onsubmit: async (event) => {
                event.preventDefault();
                error.hidden = true;
                submit.disabled = true;
                try {
                    await session.register({
                        email: email.value.trim(),
                        fullName: fullName.value.trim(),
                        phone: phone.value.trim(),
                        password: password.value,
                    });
                    toast('Регистрация прошла успешно', 'success');
                    goAfterLogin();
                } catch (e) {
                    error.textContent = e.message;
                    error.hidden = false;
                } finally {
                    submit.disabled = false;
                }
            },
        },
        el('h2', {}, 'Регистрация'),
        field('Email', email),
        field('Имя', fullName),
        field('Телефон (необязательно)', phone),
        field('Пароль', password, 'От 8 символов, нужна хотя бы одна буква и одна цифра'),
        error,
        submit,
        el('p', {class: 'muted'}, 'Уже есть аккаунт? ', el('a', {href: '#/login'}, 'Войти')));
}
