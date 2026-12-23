const Studio = require("../models/studio.model");

const list = () => Studio.findAll();

module.exports = { list };