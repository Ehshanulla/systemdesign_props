const express = require('express');
const app = express();
const http = require('http');
const server = http.createServer(app);
const { Server } = require('socket.io');
const io = new Server(server);

// Serve static files from 'public' folder
app.use(express.static('public'));

// Handle socket connections
io.on('connection', (socket) => {
  console.log('A client connected: ' + socket.id);

  // Send welcome message
  socket.emit('welcome', 'Welcome to the chat!');

  // Handle user joining
  socket.on('join', (username) => {
    socket.username = username;
    io.emit('message', `${username} has joined the chat`);
  });

  // Handle chat messages
  socket.on('message', (msg) => {
    if (socket.username) {
      io.emit('message', `${socket.username}: ${msg}`);
    }
  });

  // Handle disconnect
  socket.on('disconnect', () => {
    if (socket.username) {
      io.emit('message', `${socket.username} has left the chat`);
    }
    console.log('Client disconnected: ' + socket.id);
  });
});

// Start server
const PORT = 3000;
server.listen(PORT, () => {
  console.log(`Server running on http://localhost:${PORT}`);
});