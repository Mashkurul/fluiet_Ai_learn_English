
const mongoose = require("mongoose");

const feedSchema = new mongoose.Schema(
  {
    name: {
      type: String,
      required: true,
      trim: true
    },

    category: {
      type: String,
      enum: ["ROUGHAGE", "CONCENTRATE", "SUPPLEMENT", "OTHER"],
      required: true
    },

    unit: {
      type: String,
      enum: ["KG", "GRAM", "LITER", "ML", "BAG"],
      default: "KG"
    },

    stockQuantity: {
      type: Number,
      required: true,
      default: 0,
      min: 0
    },

    lowStockThreshold: {
      type: Number,
      default: 5,
      min: 0
    },

    supplier: {
      type: String,
      trim: true,
      default: ""
    },

    notes: {
      type: String,
      trim: true,
      default: ""
    },

    isActive: {
      type: Boolean,
      default: true
    }
  },
  { timestamps: true }
);

feedSchema.index({ name: 1 });

module.exports = mongoose.model("Feed", feedSchema);
