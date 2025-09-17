const express = require("express");
const http = require("http");
const cors = require("cors");
const { Server } = require("socket.io");
const multer = require("multer");
const path = require("path");
const { Kafka } = require("kafkajs");
const fs = require("fs");

const app = express();
const server = http.createServer(app);
app.use(cors());
app.use("/uploads", express.static("uploads"));

const kafka = new Kafka({
  clientId: "chat-app",
  brokers: ["localhost:9092"],
});
const producer = kafka.producer();
async function connectKafka() {
  await producer.connect();
  console.log("Kafka Producer connected");
}
connectKafka().catch(console.error);

// Multer configuration for image uploads
const storage = multer.diskStorage({
  destination: (req, file, cb) => {
    cb(null, "uploads/"); // Ensure 'uploads' folder exists
  },
  filename: (req, file, cb) => {
    const uniqueSuffix = Date.now() + "-" + Math.round(Math.random() * 1e9);
    cb(null, uniqueSuffix + path.extname(file.originalname));
  },
});
const upload = multer({
  storage: storage,
  fileFilter: (req, file, cb) => {
    const filetypes = /jpeg|jpg|png/;
    const extname = filetypes.test(
      path.extname(file.originalname).toLowerCase()
    );
    const mimetype = filetypes.test(file.mimetype);
    if (extname && mimetype) return cb(null, true);
    cb(new Error("Only JPEG/PNG images are allowed"));
  },
  limits: { fileSize: 5 * 1024 * 1024 }, // 5MB limit
});

// API endpoint for image upload
app.post("/api/upload", upload.single("image"), async (req, res) => {
  try {
    const filePath = req.file.path;
    const fileUrl = `/uploads/${req.file.filename}`;
    // Read image as base64 for Kafka
    const imageBase64 = fs.readFileSync(filePath, { encoding: "base64" });
    res.json({ url: fileUrl }); // Return URL for frontend display
  } catch (error) {
    res.status(400).json({ error: error.message });
  }
});

// Socket.IO setup
const io = new Server(server, {
  cors: {
    origin: "*",
    methods: ["GET", "POST"],
  },
});

io.on("connection", (socket) => {
  console.log(`User Connected: ${socket.id}`);

  socket.on("join_room", (data) => {
    socket.join(data.roomId);
    console.log(
      `User with ID: ${socket.id} joined room: ${JSON.stringify(data, null, 2)}`
    );
  });

  socket.on("send_message", async (data) => {
    // Send text message to Kafka
    await producer.send({
      topic: "messages",
      messages: [{ value: JSON.stringify({ ...data, type: "text" }) }],
    });
    // Broadcast to room
    socket.to(data.roomId).emit("receive_message", data);
    console.log(`Text message sent to Kafka: ${JSON.stringify(data, null, 2)}`);
  });

  socket.on("send_image", async (data) => {
    // Send image data to Kafka
    const filePath = `uploads/${data.url.split("/").pop()}`; // Extract filename from URL
    const imageBase64 = fs.readFileSync(filePath, { encoding: "base64" });
    const message = {
      room: data.room,
      author: data.author,
      content: imageBase64, // Base64-encoded image
      type: "image",
      filename: data.url.split("/").pop(),
    };
    await producer.send({
      topic: "messages",
      messages: [{ value: JSON.stringify(message) }],
    });
    // Broadcast to room
    socket.to(data.room).emit("receive_message", { ...data, type: "image" });
    console.log(
      `Image sent to Kafka: ${JSON.stringify(
        { ...data, type: "image" },
        null,
        2
      )}`
    );
  });

  socket.on("disconnect", () => {
    console.log("User Disconnected", socket.id);
  });
});

server.listen(3001, () => {
  console.log("SERVER RUNNING");
});
