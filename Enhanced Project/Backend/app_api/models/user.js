const { DataTypes } = require('sequelize');
const { sequelize } = require('./db')
const crypto = require('crypto');
const jwt = require('jsonwebtoken');

const User = sequelize.define( 'User',{
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true,
    },
    username: {
        type: DataTypes.STRING,
        allowNull: false,
        unique: true
    },
    name: {
        type: DataTypes.STRING,
        allowNull: false
    },
    email: {
        type: DataTypes.STRING,
        allowNull: false
    },
    phone: {
        type: DataTypes.STRING
    },
    notifications: {
        type: DataTypes.BOOLEAN,
        allowNull: false,
        defaultValue: false
    },
    passwordHash: {
        type: DataTypes.STRING(128),
        allowNull: false,
    },
    passwordSalt: {
        type: DataTypes.STRING(32),
        allowNull: false,

    }
    },
    {
        tableName: 'users',
        timestamps: false
    }
);

// Method to set the password on this record
User.prototype.setPassword = function(password){
    this.passwordSalt = crypto.randomBytes(16).toString('hex');
    this.passwordHash = crypto.pbkdf2Sync(password, this.passwordSalt, 1000, 64, 'sha512').toString('hex');
};

// Method to compare entered password against stored hash
User.prototype.validPassword = function(password) {
    var hash = crypto.pbkdf2Sync(password, this.passwordSalt, 1000, 64, 'sha512').toString('hex');
    return this.passwordHash === hash;
};

// Method to generate a JSON Web Token for the current record
User.prototype.generateJWT = function() {
    return jwt.sign(
        { // Payload for our JSON Web Token
        id: this.id,
        username: this.username
    },
    process.env.JWT_SECRET, //SECRET stored in .env file
    { expiresIn: '24h' }); //Token expires 24 hours from creation
};

module.exports = User;