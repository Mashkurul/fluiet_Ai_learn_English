
const mongoose = require("mongoose");

const feedingRecordSchema = new mongoose.Schema(
  {
    cow: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "Cow",
      required: true
    },

    feed: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "Feed",
      required: true
    },

    recordedBy: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "User",
      required: true
    },

    date: {
      type: Date,
      required: true
    },

    quantity: {
      type: Number,
      required: true,
      min: 0.001
    },

    notes: {
      type: String,
      trim: true,
      default: ""
    }
  },
  { timestamps: true }
);

feedingRecordSchema.index({ cow: 1, date: -1 });
feedingRecordSchema.index({ feed: 1, date: -1 });
feedingRecordSchema.index({ date: -1 });

module.exports = mongoose.model(
  "FeedingRecord",
  feedingRecordSchema
);
