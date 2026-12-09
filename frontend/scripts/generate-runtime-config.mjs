import { writeFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';

const apiUrl = (process.env.API_URL || 'http://localhost:8080/api').trim();
let parsedApiUrl;

try {
  parsedApiUrl = new URL(apiUrl);
} catch {
  throw new Error('API_URL debe ser una URL HTTP o HTTPS absoluta.');
}

if (!['http:', 'https:'].includes(parsedApiUrl.protocol)) {
  throw new Error('API_URL debe usar HTTP o HTTPS.');
}

const normalizedApiUrl = apiUrl.replace(/\/+$/, '');
const configPath = fileURLToPath(
  new URL('../public/runtime-config.js', import.meta.url),
);
await writeFile(
  configPath,
  `window.gymControlConfig = ${JSON.stringify({ apiUrl: normalizedApiUrl })};\n`,
);
