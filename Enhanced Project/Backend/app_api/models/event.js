const { DataTypes } = require('sequelize');
const { sequelize } = require('./db')

const Event = sequelize.define( 'Event',{
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
    },
    inventoryID: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    itemID: {
        type: DataTypes.INTEGER,
        allowNull: true
    },
    event: {
        type: DataTypes.STRING,
        allowNull: false
    },
    timestamp: {
        type: DataTypes.DATE,
        allowNull: true
    },
    },
    {
        tableName: 'events',
        timestamps: false
    }
);

module.exports = Event;