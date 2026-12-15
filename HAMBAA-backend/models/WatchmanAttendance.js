
const mongoose = require("mongoose");

const watchmanAttendanceSchema = new mongoose.Schema(
  {
    watchman: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true,
    },

    date: {
      type: String,
      required: true,
    },

    checkIn: {
      type: Date,
      required: true,
    },

    checkOut: {
      type: Date,
      default: null,
    },

    notes: {
      type: String,
      trim: true,
      default: "",
    },
  },
  { timestamps: true }
);

// One attendance record per Watchman per Bangladesh calendar date.
watchmanAttendanceSchema.index(
  { watchman: 1, date: 1 },
  { unique: true }
);

module.exports = mongoose.model(
  "WatchmanAttendance",
  watchmanAttendanceSchema
);
