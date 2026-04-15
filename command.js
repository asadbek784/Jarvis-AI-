const express = require('express');
const router = express.Router();
const Anthropic = require('@anthropic-ai/sdk');

const client = new Anthropic({ apiKey: process.env.ANTHROPIC_API_KEY });

// Buyruqni tahlil qilish
router.post('/command', async (req, res) => {
    try {
        const { command, params } = req.body;

        if (!command) {
            return res.status(400).json({ error: 'Buyruq ko\'rsatilmagan' });
        }

        const COMMAND_PROMPT = `Siz Android telefon buyruqlarini tahlil qilasiz.
Foydalanuvchi o'zbek tilida buyruq beradi. 
Buyruqni tahlil qilib quyidagi JSON formatida qaytaring:

{
  "action": "call|sms|alarm|website|open_app|browser|search|reminder|weather|calculator",
  "params": {
    "name": "kontakt ismi (agar mavjud)",
    "number": "telefon raqami (agar mavjud)",
    "message": "xabar matni (SMS uchun)",
    "time": "vaqt (HH:MM formatida)",
    "url": "URL manzil",
    "app": "ilova nomi",
    "query": "qidiruv so'zi",
    "description": "sayt tavsifi"
  },
  "confidence": 0.0-1.0,
  "response": "foydalanuvchiga o'zbek tilida javob"
}

Faqat JSON qaytaring, hech qanday qo'shimcha matn yo'q.`;

        const response = await client.messages.create({
            model: process.env.CLAUDE_MODEL || 'claude-3-haiku-20240307',
            max_tokens: 512,
            system: COMMAND_PROMPT,
            messages: [
                {
                    role: 'user',
                    content: `Buyruq: "${command}"\nQo'shimcha ma'lumot: ${params || 'yo\'q'}`
                }
            ]
        });

        const text = response.content[0].text;

        try {
            const jsonMatch = text.match(/\{[\s\S]*\}/);
            if (jsonMatch) {
                const parsed = JSON.parse(jsonMatch[0]);
                return res.json({
                    success: true,
                    result: parsed.response || 'Buyruq bajarildi',
                    action: parsed.action,
                    params: parsed.params,
                    confidence: parsed.confidence || 1.0
                });
            }
        } catch (e) {
            // JSON parse xatosi
        }

        res.json({
            success: true,
            result: text,
            action: 'answer',
            params: {}
        });

    } catch (error) {
        console.error('Command xatosi:', error.message);
        res.status(500).json({
            success: false,
            error: error.message,
            result: 'Buyruqni bajarishda xatolik'
        });
    }
});

// Maxsus buyruqlar ro'yxati
router.get('/commands/list', (req, res) => {
    res.json({
        commands: [
            { command: 'qo\'ng\'iroq qil [ism/raqam]', description: 'Telefon qilish', example: 'Akaga qo\'ng\'iroq qil' },
            { command: 'SMS yuborish [ism]ga [xabar]', description: 'SMS jo\'natish', example: 'Mamaga SMS yuborish salom deb' },
            { command: 'eslatma qo\'y [vaqt]da [nima]', description: 'Eslatma o\'rnatish', example: 'Eslatma qo\'y 8:00da sport' },
            { command: 'sayt yaratish [tavsif]', description: 'Veb-sayt yaratish', example: 'Sayt yaratish do\'kon uchun' },
            { command: 'och [ilova]', description: 'Ilova ochish', example: 'Och YouTube' },
            { command: 'och [url]', description: 'Brauzerda ochish', example: 'Och google.com' },
        ]
    });
});

module.exports = router;
