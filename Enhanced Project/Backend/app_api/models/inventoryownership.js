const { DataTypes } = require('sequelize');
const { sequelize } = require('./db')

const InventoryOwnership = sequelize.define( 'InventoryOwnership',{
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
    },
    userID: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    inventoryID: {
        type: DataTypes.INTEGER,
        allowNull: true
    }
    },
    {
        tableName: 'inventoryownerships',
        timestamps: false
    }
);

module.exports = InventoryOwnership;