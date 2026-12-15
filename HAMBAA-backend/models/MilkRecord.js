
const mongoose = require("mongoose");

const milkRecordSchema = new mongoose.Schema(
  {
    cow: {
      type: mongoose.Schema.Types.ObjectId,
      ref: "Cow",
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

    session: {
      type: String,
      enum: ["MORNING", "EVENING"],
      required: true
    },

    quantityLiters: {
      type: Number,
      required: true,
      min: 0.01
    },

    notes: {
      type: String,
      default: "",
      trim: true
    }
  },
  { timestamps: true }
);

// One record per cow, per date, per session
milkRecordSchema.index(
  { cow: 1, date: 1, session: 1 },
  { unique: true }
);

milkRecordSchema.index({ date: -1 });

module.exports = mongoose.model(
  "MilkRecord",
  milkRecordSchema
);
