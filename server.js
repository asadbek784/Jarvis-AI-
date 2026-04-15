require('dotenv').config();
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
const rateLimit = require('express-rate-limit');

const chatRoutes = require('./routes/chat');
const commandRoutes = require('./routes/command');
const websiteRoutes = require('./routes/website');
const automationRoutes = require('./routes/automation');

const app = express();
const PORT = process.env.PORT || 3000;

// ---- Middleware ----
app.use(helmet({ contentSecurityPolicy: false }));
app.use(cors({
    origin: '*',
    methods: ['GET', 'POST', 'PUT', 'DELETE'],
    allowedHeaders: ['Content-Type', 'Authorization']
}));
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));
app.use(morgan('dev'));

// Rate limiting
const limiter = rateLimit({
    windowMs: 60 * 1000, // 1 daqiqa
    max: 60,
    message: { error: 'Juda ko\'p so\'rov. Biroz kuting.' }
});
app.use('/api/', limiter);

// ---- API kalit tekshiruvi (ixtiyoriy) ----
const authMiddleware = (req, res, next) => {
    const requiredKey = process.env.API_KEY;
    if (!requiredKey) return next(); // Agar kalit yo'q bo'lsa, o'tkazib yuborish

    const authHeader = req.headers['authorization'];
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
        return res.status(401).json({ error: 'Avtorizatsiya talab etiladi' });
    }
    const token = authHeader.split(' ')[1];
    if (token !== requiredKey) {
        return res.status(403).json({ error: 'Noto\'g\'ri API kalit' });
    }
    next();
};

// ---- Yo'nalishlar ----
app.get('/', (req, res) => {
    res.json({
        name: 'JARVIS AI Server',
        version: '1.0.0',
        status: 'ishlayapti',
        time: new Date().toISOString(),
        endpoints: [
            'POST /api/chat',
            'POST /api/command',
            'POST /api/generate-website',
            'POST /api/automation/schedule',
            'GET  /api/automation/list',
            'DELETE /api/automation/:id'
        ]
    });
});

// Health check
app.get('/health', (req, res) => {
    res.json({ status: 'ok', uptime: process.uptime() });
});

app.use('/api', authMiddleware, chatRoutes);
app.use('/api', authMiddleware, commandRoutes);
app.use('/api', authMiddleware, websiteRoutes);
app.use('/api', authMiddleware, automationRoutes);

// ---- 404 ----
app.use((req, res) => {
    res.status(404).json({ error: 'Yo\'nalish topilmadi: ' + req.path });
});

// ---- Xato boshqaruvi ----
app.use((err, req, res, next) => {
    console.error('Server xatosi:', err.stack);
    res.status(500).json({ error: 'Ichki server xatosi', message: err.message });
});

// ---- Serverni ishga tushirish ----
app.listen(PORT, '0.0.0.0', () => {
    console.log(`\n⚡ JARVIS AI Server ishga tushdi!`);
    console.log(`📡 Manzil: http://0.0.0.0:${PORT}`);
    console.log(`🔑 API kalit: ${process.env.API_KEY ? 'O\'rnatilgan' : 'O\'rnatilmagan (ochiq)'}`);
    console.log(`🤖 Claude model: ${process.env.CLAUDE_MODEL || 'claude-3-haiku-20240307'}`);
    console.log(`\nEndpointlar:`);
    console.log(`  POST http://localhost:${PORT}/api/chat`);
    console.log(`  POST http://localhost:${PORT}/api/command`);
    console.log(`  POST http://localhost:${PORT}/api/generate-website`);
    console.log(`  POST http://localhost:${PORT}/api/automation/schedule\n`);
});

module.exports = app;
