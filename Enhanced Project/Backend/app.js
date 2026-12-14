var express = require('express');
var logger = require('morgan');
var apiRouter = require('./app_api/routes/index');
require('dotenv').config();
// Require models before database connection occurs to establish the correct tables
require('./app_api/models/modelrelationships');


// Bring in the database
var sequelize = require('./app_api/models/db');

// Wire in the authentication module
var passport = require('passport');
require('./app_api/config/passport');

var app = express();

app.use(logger('dev'));
app.use(express.json());
app.use(express.urlencoded({ extended: false }));
app.use(passport.initialize());

// wire-up route to controller
app.use('/api', apiRouter);

// Catch unauthorized error and create 401
app.use((err, req, res, next) => {
  if(err.name === 'UnauthorizedError') {
    res.status(401).json({"message": err.name + ": " + err.message});
  }
});

// Catch and create 404 error
app.use(function(req, res, next) {
  res.status(404).json({"message": err.name + ": " + err.message});
});

// Error handler
app.use(function(err, req, res, next) {
  // Set locals, only providing error in development
  res.locals.message = err.message;
  res.locals.error = req.app.get('env') === 'development' ? err : {};

  res.status(err.status || 500);
});

// Define port to be used by listener
const app_PORT = process.env.PORT || '3000';

// 
async function initializeServer() {
  try {
    await sequelize.connect();
    app.listen(app_PORT, () =>{ console.log(`Listening on port ${app_PORT}`)});
  } catch (error) {
    console.error('Error: ', error)
    process.exit(1);
  }
}

initializeServer();

module.exports = app;