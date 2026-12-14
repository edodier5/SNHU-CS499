const { DataTypes } = require('sequelize');
const { sequelize } = require('./db')

const Inventory = sequelize.define( 'Inventory',{
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
    },
    name: {
        type: DataTypes.STRING,
        allowNull: false
    },
    location: {
        type: DataTypes.STRING,
        allowNull: true
    },
    creatorID: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    description: {
        type: DataTypes.STRING,
        allowNull: true,
        defaultValue: false
    },
    lastEvent: {
        type: DataTypes.DATE,
        allowNull: true,
    }
    },
    {
        tableName: 'inventories',
        timestamps: false
    }
);

module.exports = Inventory;