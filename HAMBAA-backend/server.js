
require("dotenv").config();

const express = require("express");
const cors = require("cors");
const helmet = require("helmet");
const connectDatabase = require("./config/database");
const cowRoutes = require("./routes/cowRoutes");
const milkRoutes = require("./routes/milkRoutes");
const feedRoutes = require("./routes/feedRoutes");
const feedingRoutes = require("./routes/feedingRoutes");
const healthRoutes = require("./routes/healthRoutes");
const cleaningRoutes = require("./routes/cleaningRoutes");
const watchmanRoutes = require("./routes/watchmanRoutes");
const salesRoutes = require("./routes/salesRoutes");
const employeeRoutes = require("./routes/employeeRoutes");
const dashboardRoutes = require("./routes/dashboardRoutes");


const app = express();

app.use(helmet());
app.use(cors());
app.use(express.json());

// Health check API
app.get("/api/health", (req, res) => {
  res.status(200).json({
    success: true,
    message: "HAMBAA Backend is running!",
    database: "MongoDB Atlas"
  });
});

const PORT = process.env.PORT || 5000;

const startServer = async () => {
  await connectDatabase();

const authRoutes = require("./routes/authRoutes");

// Authentication routes
app.use("/api/auth", authRoutes);
app.use("/api/cows", cowRoutes);
app.use("/api/milk", milkRoutes);
app.use("/api/feeds", feedRoutes);
app.use("/api/feeding", feedingRoutes);
app.use("/api/health", healthRoutes);
app.use("/api/cleaning", cleaningRoutes);
app.use("/api/watchman", watchmanRoutes);
app.use("/api/sales", salesRoutes);
app.use("/api/employees", employeeRoutes);
app.use("/api/dashboard", dashboardRoutes);

  app.listen(PORT, "0.0.0.0", () => {
    console.log(`HAMBAA server running on port ${PORT}`);
  });
};

startServer();
