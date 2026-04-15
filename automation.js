const express = require('express');
const router = express.Router();

// Xotira bazasida saqlash (real loyihada SQLite yoki MongoDB)
const tasks = new Map();
let taskIdCounter = 1;

// Vazifa qo'shish
router.post('/automation/schedule', (req, res) => {
    try {
        const { type, time, message, repeat, data } = req.body;

        if (!type || !message) {
            return res.status(400).json({ error: 'type va message majburiy' });
        }

        const task = {
            id: taskIdCounter++,
            type,           // 'alarm' | 'reminder' | 'sms' | 'call'
            time: time || null,
            message,
            repeat: repeat || false,  // kunlik takrorlash
            data: data || {},
            created: new Date().toISOString(),
            active: true
        };

        tasks.set(task.id, task);

        console.log('Yangi vazifa:', task);

        res.json({
            success: true,
            task,
            message: `Vazifa ${task.id} muvaffaqiyatli yaratildi`
        });

    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

// Barcha vazifalarni ko'rish
router.get('/automation/list', (req, res) => {
    const taskList = Array.from(tasks.values())
        .filter(t => t.active)
        .sort((a, b) => b.id - a.id);

    res.json({
        success: true,
        tasks: taskList,
        total: taskList.length
    });
});

// Bitta vazifani ko'rish
router.get('/automation/:id', (req, res) => {
    const id = parseInt(req.params.id);
    const task = tasks.get(id);

    if (!task) {
        return res.status(404).json({ error: 'Vazifa topilmadi' });
    }

    res.json({ success: true, task });
});

// Vazifani yangilash
router.put('/automation/:id', (req, res) => {
    const id = parseInt(req.params.id);
    const task = tasks.get(id);

    if (!task) {
        return res.status(404).json({ error: 'Vazifa topilmadi' });
    }

    const updated = { ...task, ...req.body, id };
    tasks.set(id, updated);

    res.json({ success: true, task: updated });
});

// Vazifani o'chirish
router.delete('/automation/:id', (req, res) => {
    const id = parseInt(req.params.id);
    const task = tasks.get(id);

    if (!task) {
        return res.status(404).json({ error: 'Vazifa topilmadi' });
    }

    task.active = false;
    tasks.set(id, task);

    res.json({ success: true, message: `Vazifa ${id} o'chirildi` });
});

// Barcha vazifalarni tozalash
router.delete('/automation', (req, res) => {
    tasks.clear();
    taskIdCounter = 1;
    res.json({ success: true, message: 'Barcha vazifalar o\'chirildi' });
});

// Reminder tahlili (Claude orqali vaqtni aniqlash)
router.post('/automation/parse-time', async (req, res) => {
    try {
        const { text } = req.body;
        if (!text) return res.status(400).json({ error: 'Matn kerak' });

        // Oddiy regex bilan vaqtni aniqlash
        const timePatterns = [
            /(\d{1,2}):(\d{2})/,         // HH:MM
            /(\d{1,2})\s*da/i,            // N-da
            /ertalab\s*(\d{1,2})/i,       // ertalab N
            /kechqurun\s*(\d{1,2})/i,     // kechqurun N
        ];

        let hour = null, minute = 0;

        for (const pattern of timePatterns) {
            const match = text.match(pattern);
            if (match) {
                hour = parseInt(match[1]);
                minute = match[2] ? parseInt(match[2]) : 0;
                break;
            }
        }

        if (hour !== null) {
            // Kechqurun sozlash
            if (text.includes('kechqurun') && hour < 12) hour += 12;
            if (text.includes('pm') && hour < 12) hour += 12;
        }

        res.json({
            success: true,
            hour,
            minute,
            timeString: hour !== null ? `${String(hour).padStart(2,'0')}:${String(minute).padStart(2,'0')}` : null,
            found: hour !== null
        });

    } catch (error) {
        res.status(500).json({ error: error.message });
    }
});

module.exports = router;
