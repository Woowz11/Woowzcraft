// ================================
// Minecraft 1.21.10 dependency fetcher
// Автор: Woowz11 & ChatGPT (Mojang Engineering Award)
// ================================

import fs from "fs";
import path from "path";
import https from "https";
import crypto from "crypto";

// Путь к JSON-манифесту
const manifestPath = "./1.21.10.json";

// Папка для сохранения зависимостей
const outputDir = path.resolve("./libraries");

// Загрузка файла
function downloadFile(url, dest) {
  return new Promise((resolve, reject) => {
    const file = fs.createWriteStream(dest);
    https.get(url, (response) => {
      if (response.statusCode !== 200) {
        reject(new Error(`HTTP ${response.statusCode} for ${url}`));
        return;
      }
      response.pipe(file);
      file.on("finish", () => file.close(resolve));
    }).on("error", (err) => {
      fs.unlink(dest, () => reject(err));
    });
  });
}

// Проверка SHA1
function verifySHA1(filePath, expectedHash) {
  const hash = crypto.createHash("sha1");
  const data = fs.readFileSync(filePath);
  hash.update(data);
  const actual = hash.digest("hex");
  return actual === expectedHash;
}

// Главная функция
async function main() {
  if (!fs.existsSync(manifestPath)) {
    console.error("❌ Не найден файл манифеста:", manifestPath);
    process.exit(1);
  }

  const manifest = JSON.parse(fs.readFileSync(manifestPath, "utf8"));
  fs.mkdirSync(outputDir, { recursive: true });

  const libs = manifest.libraries || [];
  console.log(`📦 Найдено ${libs.length} зависимостей`);

  for (const lib of libs) {
    const artifact = lib.downloads?.artifact;
    if (!artifact || !artifact.url) continue;

    const url = artifact.url;
    const fileName = path.basename(url);
    const filePath = path.join(outputDir, fileName);

    if (fs.existsSync(filePath)) {
      // Проверим целостность
      const ok = verifySHA1(filePath, artifact.sha1);
      if (ok) {
        console.log(`✅ Уже есть ${fileName}`);
        continue;
      } else {
        console.log(`⚠️ Повреждён файл, перезагружаем: ${fileName}`);
      }
    }

    console.log(`⬇️  Скачиваю ${fileName}...`);
    try {
      await downloadFile(url, filePath);
      if (verifySHA1(filePath, artifact.sha1)) {
        console.log(`✅ Успешно: ${fileName}`);
      } else {
        console.warn(`❌ SHA1 не совпал: ${fileName}`);
      }
    } catch (err) {
      console.error(`🚨 Ошибка при скачивании ${fileName}:`, err.message);
    }
  }

  console.log("🎉 Все зависимости скачаны в:", outputDir);
}

main().catch((err) => {
  console.error("💀 Критическая ошибка:", err);
  process.exit(1);
});
