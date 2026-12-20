import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import vm from 'node:vm';

const file = process.argv[2];
assert.ok(file, 'Передай шлях до виправленого app.js');
const source = readFileSync(file, 'utf8');

function renderWelcome(query) {
    const welcome = { textContent: '', addEventListener() {} };
    Object.defineProperty(welcome, 'innerHTML', {
        set() { assert.fail('Привітання не повинне записуватись як HTML'); }
    });
    const placeholder = { addEventListener() {} };
    vm.runInNewContext(source, {
        URLSearchParams, location: { search: query },
        document: { getElementById: id => id === 'welcome' ? welcome : placeholder },
    }, { filename: file, timeout: 1000 });
    return welcome.textContent;
}

assert.equal(renderWelcome(''), 'Вітаємо у прокаті!');
const sample = 'Розмір: A < B & B > C';
assert.equal(renderWelcome('?' + new URLSearchParams({ welcome: sample })), sample);
console.log('OK: стандартне й передане привітання відображаються як текст.');
