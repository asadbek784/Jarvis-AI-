const express = require('express');
const router = express.Router();
const Anthropic = require('@anthropic-ai/sdk');
const path = require('path');
const fs = require('fs');

const client = new Anthropic({ apiKey: process.env.ANTHROPIC_API_KEY });

const WEBSITE_SYSTEM = `Siz professional veb-dasturchi va dizaynersiiz.
Foydalanuvchi tavsifiga asoslanib TO'LIQ, CHIROYLI, ZAMONAVIY HTML sahifa yarating.
Quyidagi talablar:
1. Barcha CSS inline yoki <style> tegida bo'lsin
2. JavaScript <script> tegida bo'lsin
3. Tashqi CDN ishlatishingiz mumkin (Bootstrap, Font Awesome, Google Fonts)
4. Mobil uchun ham moslashtirilgan (responsive) bo'lsin
5. O'zbek tilida yozilgan bo'lsin
6. Zamonaviy, professional ko'rinishda bo'lsin
7. Faqat HTML kodi qaytaring - hech qanday izoh yoki tushuntirish yo'q
Sahifaning to'liq HTML kodini qaytaring. <!DOCTYPE html> dan boshlab </html> gacha.`;

router.post('/generate-website', async (req, res) => {
    try {
        const { description, style = 'zamonaviy', language = 'uz' } = req.body;

        if (!description || description.trim() === '') {
            return res.status(400).json({ error: 'Sayt tavsifi bo\'sh bo\'lishi mumkin emas' });
        }

        console.log('Sayt yaratilmoqda:', description);

        const prompt = `Quyidagi tavsifga asoslanib to'liq HTML sahifa yarat:

Tavsif: "${description}"
Uslub: ${style}
Til: O'zbek

Sahifada bo'lishi kerak:
- Chiroyli header (navigatsiya bilan)
- Asosiy kontent qismi
- Footer
- Professional ranglar va fontlar
- Animatsiyalar (CSS orqali)
- Mobil-moslashtirilgan dizayn

Faqat HTML kod qaytaring.`;

        const response = await client.messages.create({
            model: process.env.CLAUDE_MODEL || 'claude-3-haiku-20240307',
            max_tokens: 4096,
            system: WEBSITE_SYSTEM,
            messages: [{ role: 'user', content: prompt }]
        });

        let html = response.content[0].text;

        // Markdown kod blokini tozalash
        html = html.replace(/```html\n?/gi, '').replace(/```\n?/g, '').trim();

        // HTML boshlanishini tekshirish
        if (!html.startsWith('<!DOCTYPE') && !html.startsWith('<html')) {
            const startIdx = html.indexOf('<!DOCTYPE');
            if (startIdx !== -1) {
                html = html.substring(startIdx);
            }
        }

        // Faylga saqlash (ixtiyoriy)
        const outputDir = path.join(__dirname, '../generated');
        if (!fs.existsSync(outputDir)) fs.mkdirSync(outputDir, { recursive: true });

        const fileName = `site_${Date.now()}.html`;
        const filePath = path.join(outputDir, fileName);
        fs.writeFileSync(filePath, html, 'utf8');

        console.log('Sayt saqlandi:', filePath);

        res.json({
            success: true,
            html: html,
            fileName: fileName,
            message: 'Sayt muvaffaqiyatli yaratildi',
            tokens: {
                input: response.usage.input_tokens,
                output: response.usage.output_tokens
            }
        });

    } catch (error) {
        console.error('Sayt yaratish xatosi:', error.message);
        res.status(500).json({
            success: false,
            error: error.message,
            html: `<!DOCTYPE html>
<html lang="uz">
<head><meta charset="UTF-8"><title>Xatolik</title></head>
<body style="font-family:sans-serif;text-align:center;padding:50px;background:#1a1a2e;color:#fff;">
<h1 style="color:#ff5252">⚠ Xatolik</h1>
<p>${error.message}</p>
</body>
</html>`
        });
    }
});

// Yaratilgan saytlar ro'yxati
router.get('/websites', (req, res) => {
    const outputDir = path.join(__dirname, '../generated');
    if (!fs.existsSync(outputDir)) {
        return res.json({ websites: [] });
    }

    const files = fs.readdirSync(outputDir)
        .filter(f => f.endsWith('.html'))
        .map(f => ({
            name: f,
            created: fs.statSync(path.join(outputDir, f)).ctime,
            size: fs.statSync(path.join(outputDir, f)).size
        }))
        .sort((a, b) => b.created - a.created);

    res.json({ websites: files });
});

// Yaratilgan saytni ko'rish
router.get('/websites/:fileName', (req, res) => {
    const filePath = path.join(__dirname, '../generated', req.params.fileName);
    if (!fs.existsSync(filePath)) {
        return res.status(404).json({ error: 'Fayl topilmadi' });
    }
    res.setHeader('Content-Type', 'text/html; charset=utf-8');
    res.sendFile(filePath);
});

module.exports = router;
