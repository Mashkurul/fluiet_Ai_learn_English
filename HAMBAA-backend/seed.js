
require("dotenv").config();

const mongoose = require("mongoose");
const bcrypt = require("bcryptjs");
const User = require("./models/User");

const demoUsers = [
  {
    name: "Farm Owner",
    email: "owner@hamba.com",
    password: "owner123",
    role: "FARM_OWNER"
  },
  {
    name: "Cow Worker",
    email: "worker@hamba.com",
    password: "worker123",
    role: "COW_WORKER"
  },
  {
    name: "Cleaner",
    email: "cleaner@hamba.com",
    password: "cleaner123",
    role: "CLEANER"
  },
  {
    name: "Watchman",
    email: "watchman@hamba.com",
    password: "watchman123",
    role: "WATCHMAN"
  },
  {
    name: "Salesman",
    email: "sales@hamba.com",
    password: "sales123",
    role: "SALESMAN"
  }
];

const seedUsers = async () => {
  try {
    await mongoose.connect(process.env.MONGODB_URI);

    for (const item of demoUsers) {
      const existingUser = await User.findOne({
        email: item.email
      });

      if (existingUser) {
        console.log(`Already exists: ${item.email}`);
        continue;
      }

      const hashedPassword = await bcrypt.hash(
        item.password,
        12
      );

      await User.create({
        ...item,
        password: hashedPassword
      });

      console.log(`Created: ${item.email}`);
    }

    console.log("HAMBAA demo users setup completed!");

  } catch (error) {
    console.error(error.message);
  } finally {
    await mongoose.disconnect();
  }
};

seedUsers();
