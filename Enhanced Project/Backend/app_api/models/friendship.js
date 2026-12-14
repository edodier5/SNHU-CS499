const { DataTypes } = require('sequelize');
const { sequelize } = require('./db')

const Friendship = sequelize.define( 'Friendship',{
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
    },
    userID: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    friendUserID: {
        type: DataTypes.INTEGER,
        allowNull: false
    }
    },
    {
        tableName: 'friendships',
        timestamps: false
    }
);

module.exports = Friendship;