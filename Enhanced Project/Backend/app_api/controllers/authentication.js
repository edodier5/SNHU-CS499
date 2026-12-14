const passport = require('passport');
const User = require('../models/user');

const register = async (req, res) => {
    // Validate message to insure that all parameters are present
    if (!req.body.username || !req.body.name 
        || !req.body.email || !req.body.phone
        || !req.body.password){
        return res.status(400).json({"message": "All fields required"});
    }
    const user = User.build(
        {
            username: req.body.username,    // Set username
            name: req.body.name,            // Set name
            email: req.body.email,          // Set e-mail address
            phone: req.body.phone,          // Set phone number
            notifications: false            // Set notifs preference to false by default
        }
    );
    user.setPassword(req.body.password); // Set user password
    const q = await user.save();

    if(!q) {
        // Database returned no data
        return res .status(400).json(err);
    } else {
        // Return new user token
        const token = user.generateJWT();
        return res.status(200).json({token});
    }
};

const login = (req, res) => {
    // Validate message to ensure that email and password are present.
    if (!req.body.username || !req.body.password) {
        return res.status(400).json({"message": "All fields required"});
    }
    // Delegate authentication to passport module
    passport.authenticate('local', (err, user, info) => {
        if (err) {
            // Error in Authentication Process
            return res.status(404).json(err);
        }
        if (user) { // Auth succeeded - generate JWT and return to caller
            const token = user.generateJWT();
            res.status(200).json({token});
        } else { // Auth failed return error
            res.status(401).json(info);
        }
    }) (req, res);
};

const updateNotifications = async (req, res) => {
    try{
        const user = await User.findByPk(req.auth.id);
        if (!user) {
            return res.status(404).json();
        }
    
        user.set({
            notifications: req.body.notifications,
        });
        await user.save();
        return res.status(201).json();
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const getNotifications = async (req, res) => {
    try{
        const user = await User.findOne({
            where: {
                id: req.auth.id
             },
              attributes: ['notifications']
            });
        if (!user) {
            return res.status(404).json();
        }
        return res.status(200).json(user);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

const getUserAccount = async(req, res) => {
    try {
        const user = await User.findOne({
            where: {
                id: req.auth.id
            },
            attributes:[
                'username',
                'name',
                'email',
                'phone',
                'notifications'
            ]
        });
        if (!user) {
            return res.status(404).json();
        }


        return res.status(200).json(user);
    } catch (error) {
        return res.status(500).json({message: error.message});
    }
};

// Export methods that drive endpoints
module.exports = {
    register,
    login,
    updateNotifications,
    getNotifications,
    getUserAccount
};