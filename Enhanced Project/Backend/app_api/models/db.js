const mysql = require('mysql2/promise')
const { Sequelize } = require('sequelize');
const readLine = require('readline');

// Acquire private DB information from .env file
require('dotenv').config();

const sequelize = new Sequelize(process.env.DB_NAME, process.env.DB_USER, process.env.DB_PASSWORD,
    {
        host: process.env.DB_HOST,
        port: process.env.DB_PORT,
        dialect: 'mysql',
        logging: false
    }
);

// Build the connection and monitor connection events
const connect = async () => {
    try {
        const connection = await mysql.createConnection({
            host: process.env.DB_HOST,
            port: process.env.DB_PORT,
            user: process.env.DB_USER,
            password: process.env.DB_PASSWORD
        });
        // Develop a query to create the database if it doesnt exist on mysql server
        const queryString = 'CREATE DATABASE IF NOT EXISTS ' + process.env.DB_NAME + ';'
        await connection.query(queryString);
        await connection.end();

        await sequelize.authenticate();
        console.log('Connection has been established successfully to ' + process.env.DB_NAME);

        // Use Sequelize connection to ensure tables of database are synced with application data models
        await sequelize.sync();
        console.log('Database tables have been confirmed.');
    } catch (error) {
        console.error('Unable to connect to the database: ', error);
        throw error;
    }
}

// Windows specific listener
if(process.platform === 'win32'){
    const r1 = readLine.createInterface({
        input: process.stdin,
        output: process.stdout
    });
    r1.on('SIGINT', () => {
        process.emit("SIGINT");
    });
}

// Configure for Graceful Shutdown
const gracefulShutdown = async (msg) => {
    try {
        await sequelize.close();
        console.log(`Sequelize disconnected through ${msg}`)
    } catch (error) {
        console.error('Unable to disconnect from the database:', error);
    }
};

// Event Listeners to process graceful shutdowns
// Shutdown invoked by nodemon signal
process.once('SIGUSR2', () => {
    gracefulShutdown('nodemon restart');
    process.kill(process.pid, 'SIGUSR2');
});

// Shutdown invoked by app termination
process.on('SIGINT', () => {
    gracefulShutdown('app termination');
    process.exit(0);
});

// Shutdown invoked by container termination
process.on('SIGTERM', () => {
    gracefulShutdown('app shutdown');
    process.exit(0);
});

module.exports = { sequelize, connect };