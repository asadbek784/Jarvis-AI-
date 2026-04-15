const express = require('express');
const router = express.Router();
const Anthropic = require('@anthropic-ai/sdk');

const client = new Anthropic({ apiKey: process.env.ANTHROPIC_API_KEY });

// Conversation tarixi (xotira - real loyihada DB ishlatiladi)
const conversationHistory = new Map();

const SYSTEM_PROMPT = `Siz JARVIS - aqlli Android telefon yordamchisisiz. 
O'zbek tilida muloqot qiling. Quyidagi imkoniyatlaringiz bor:

1. QOʻNGIRIQ: "qo'ng'iroq qil [ism/raqam]" - telefon qilish
2. SMS: "sms yuborish [ism]ga [xabar]" - SMS jo'natish  
3. ESLATMA: "eslatma qo'y [vaqt]da [nima]" - alarm o'rnatish
4. SAYT: "sayt yaratish [tavsif]" - veb-sayt yaratish
5. ILOVA: "och [ilova nomi]" - ilova ishga tushirish
6. BRAUZER: "oч [url]" - sayt ochish
7. UMUMIY: istalgan savollarga javob berish

Qisqa, aniq va foydali javob bering. 
Buyruq aniqlanganda: 
{"action": "call/sms/alarm/website/open_app/browser/answer", "params": {...}, "message": "foydalanuvchiga xabar"}
formatida JSON javob bering.
Oddiy savol bo'lsa oddiy matn bering.`;

router.post('/chat', async (req, res) => {
    try {
        const { message, sessionId = 'default' } = req.body;

        if (!message || message.trim() === '') {
            return res.status(400).json({ error: 'Xabar bo\'sh bo\'lishi mumkin emas' });
        }

        // Conversation tarixini olish
        if (!conversationHistory.has(sessionId)) {
            conversationHistory.set(sessionId, []);
        }
        const history = conversationHistory.get(sessionId);

        // Yangi xabar qo'shish
        history.push({ role: 'user', content: message });

        // So'ngi 20 ta xabarni saqlash (token limit)
        if (history.length > 20) {
            history.splice(0, history.length - 20);
        }

        const response = await client.messages.create({
            model: process.env.CLAUDE_MODEL || 'claude-3-haiku-20240307',
            max_tokens: 1024,
            system: SYSTEM_PROMPT,
            messages: history
        });

        const replyText = response.content[0].text;

        // Javobni tarixga qo'shish
        history.push({ role: 'assistant', content: replyText });

        // JSON buyruq tekshiruvi
        let action = null;
        let displayMessage = replyText;

        try {
            const jsonMatch = replyText.match(/\{[\s\S]*\}/);
            if (jsonMatch) {
                const parsed = JSON.parse(jsonMatch[0]);
                if (parsed.action) {
                    action = parsed;
                    displayMessage = parsed.message || replyText;
                }
            }
        } catch (e) {
            // JSON emas, oddiy matn
        }

        res.json({
            reply: displayMessage,
            action: action,
            usage: {
                input_tokens: response.usage.input_tokens,
                output_tokens: response.usage.output_tokens
            }
        });

    } catch (error) {
        console.error('Chat xatosi:', error.message);
        res.status(500).json({
            error: 'Xatolik yuz berdi',
            reply: 'Kechirasiz, hozir javob bera olmayapman. Server bilan bog\'laning.'
        });
    }
});

// Conversation tarixini tozalash
router.delete('/chat/history/:sessionId', (req, res) => {
    const { sessionId } = req.params;
    conversationHistory.delete(sessionId);
    res.json({ success: true, message: 'Tarix tozalandi' });
});

// Conversation tarixini ko'rish
router.get('/chat/history/:sessionId', (req, res) => {
    const { sessionId } = req.params;
    const history = conversationHistory.get(sessionId) || [];
    res.json({ sessionId, history, count: history.length });
});

module.exports = router;
