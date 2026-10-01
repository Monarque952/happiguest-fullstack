#!/usr/bin/env node
import fs from 'node:fs';
import path from 'node:path';

const BLOCKED = [
  /(^|\b)AGPL(?:-|\b)/i,
  /(^|\b)GPL-(?:1|2|3)(?:\.0)?(?:-|\b)/i,
  /(^|\b)GPLv?(?:1|2|3)(?:\b|\+)/i,
  /SSPL/i,
  /BUSL/i,
  /Business Source/i,
  /Commons Clause/i,
  /Non[- ]Commercial/i,
  /CC-BY-NC/i,
];

const REVIEW = [
  /LGPL/i,
  /MPL/i,
  /EPL/i,
  /CDDL/i,
];

export function classifyLicense(raw) {
  const license = String(raw ?? '').trim();
  if (!license) return { status: 'unknown', license: '(missing)' };
  if (BLOCKED.some((pattern) => pattern.test(license))) {
    return { status: 'blocked', license };
  }
  if (REVIEW.some((pattern) => pattern.test(license))) {
    return { status: 'review', license };
  }
  return { status: 'allowed', license };
}

export function auditLockfile(lockfile) {
  const findings = [];
  const packages = lockfile?.packages ?? {};
  for (const [pkgPath, meta] of Object.entries(packages)) {
    if (!pkgPath || !meta || typeof meta !== 'object') continue;
    const name = meta.name ?? pkgPath.replace(/^node_modules\//, '');
    const version = meta.version ?? '(unknown)';
    const result = classifyLicense(meta.license);
    findings.push({ name, version, path: pkgPath, ...result });
  }
  return findings;
}

function main(argv) {
  if (argv.length === 0) {
    console.error('Usage: node scripts/check-npm-license-policy.mjs <package-lock.json> [...]');
    return 2;
  }

  let blockedCount = 0;
  let reviewCount = 0;
  let unknownCount = 0;

  for (const input of argv) {
    const fullPath = path.resolve(input);
    const lockfile = JSON.parse(fs.readFileSync(fullPath, 'utf8'));
    const findings = auditLockfile(lockfile);
    console.log(`\n${input}: ${findings.length} package entries audited`);

    for (const finding of findings) {
      if (finding.status === 'blocked') {
        blockedCount += 1;
        console.error(`BLOCKED ${finding.name}@${finding.version}: ${finding.license}`);
      } else if (finding.status === 'review') {
        reviewCount += 1;
        console.warn(`REVIEW  ${finding.name}@${finding.version}: ${finding.license}`);
      } else if (finding.status === 'unknown') {
        unknownCount += 1;
        console.warn(`UNKNOWN ${finding.name}@${finding.version}: no license metadata in lockfile`);
      }
    }
  }

  console.log(`\nSummary: blocked=${blockedCount}, review=${reviewCount}, unknown=${unknownCount}`);
  return blockedCount > 0 ? 1 : 0;
}

if (process.argv[1] && path.resolve(process.argv[1]) === path.resolve(new URL(import.meta.url).pathname)) {
  process.exitCode = main(process.argv.slice(2));
}
