const { DataTypes } = require('sequelize');
const { sequelize } = require('./db')

const Item = sequelize.define( 'Item',{
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
    },
    inventoryID: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    itemName: {
        type: DataTypes.STRING,
        allowNull: false
    },
    quantity: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    description: {
        type: DataTypes.STRING,
        allowNull: true,
        defaultValue: null
    },
    price: {
        type: DataTypes.DECIMAL,
        allowNull: true,
    }
    },
    {
        tableName: 'items',
        timestamps: false
    }
);

module.exports = Item;