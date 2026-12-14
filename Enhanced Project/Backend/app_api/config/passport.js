const passport = require('passport');
const LocalStrategy = require('passport-local').Strategy;
const User = require('../models/user');

passport.use(
    new LocalStrategy(
        {
            usernameField: 'username',
        },
        async (username, password, done) => {
            const q = await User.findOne({ where: {username: username }});
            if (!q) {
                return done(null, false, {
                    message: 'Incorrect username.',
                });
            }
            if (!q.validPassword(password)){
                return done(null, false, {
                    message: 'Incorrect password.',
                });
            }
            return done(null, q);
        }
    )
);