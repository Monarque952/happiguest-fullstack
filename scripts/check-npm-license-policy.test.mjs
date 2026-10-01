import test from 'node:test';
import assert from 'node:assert/strict';
import { auditLockfile, classifyLicense } from './check-npm-license-policy.mjs';

test('permits permissive licenses', () => {
  for (const value of ['MIT', 'Apache-2.0', 'BSD-3-Clause', 'ISC']) {
    assert.equal(classifyLicense(value).status, 'allowed');
  }
});

test('requires review for weak copyleft without blocking it', () => {
  for (const value of ['LGPL-3.0-or-later', 'MPL-2.0', 'EPL-2.0']) {
    assert.equal(classifyLicense(value).status, 'review');
  }
});

test('blocks strong copyleft and source-available licenses', () => {
  for (const value of ['AGPL-3.0-only', 'GPL-2.0-only', 'GPL-3.0-or-later', 'SSPL-1.0', 'BUSL-1.1']) {
    assert.equal(classifyLicense(value).status, 'blocked');
  }
});

test('does not misclassify LGPL as GPL', () => {
  assert.equal(classifyLicense('LGPL-3.0-or-later').status, 'review');
});

test('blocks missing or explicitly unlicensed dependency metadata pending review', () => {
  assert.equal(classifyLicense(undefined).status, 'blocked');
  assert.equal(classifyLicense('').status, 'blocked');
  assert.equal(classifyLicense('UNLICENSED').status, 'blocked');
  assert.equal(classifyLicense('SEE LICENSE IN LICENSE').status, 'blocked');
});

test('audits npm lockfile package metadata', () => {
  const findings = auditLockfile({
    packages: {
      '': { name: 'app', version: '1.0.0' },
      'node_modules/a': { name: 'a', version: '1.0.0', license: 'MIT' },
      'node_modules/b': { name: 'b', version: '2.0.0', license: 'LGPL-3.0-or-later' },
      'node_modules/c': { name: 'c', version: '3.0.0', license: 'AGPL-3.0-only' },
    },
  });
  assert.deepEqual(
    findings.map(({ name, status }) => [name, status]),
    [['a', 'allowed'], ['b', 'review'], ['c', 'blocked']],
  );
});
