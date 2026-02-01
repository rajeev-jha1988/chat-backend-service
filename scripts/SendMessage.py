import websocket
import json
import time
import threading


class ChatClient:
    def __init__(self, url, user_id, group_id):
        self.url = url
        self.user_id = user_id
        self.group_id = group_id
        self.ws = None
        self.connected = False

    def on_message(self, ws, message):
        """Handle incoming messages"""
        print(f"Received: {message}")

    def on_error(self, ws, error):
        """Handle errors"""
        print(f"Error: {error}")

    def on_close(self, ws, close_status_code, close_msg):
        """Handle connection close"""
        print("Connection closed")
        self.connected = False

    def on_open(self, ws):
        """Handle connection open"""
        print("Connected to WebSocket")
        self.connected = True

        # Send STOMP CONNECT frame
        connect_frame = "CONNECT\naccept-version:1.2\n\n\x00"
        ws.send(connect_frame)
        time.sleep(0.5)

        # Subscribe to group messages
        subscribe_frame = f"SUBSCRIBE\nid:sub-0\ndestination:/user/1/topic/group.{self.group_id}\n\n\x00"
        ws.send(subscribe_frame)
        print(f"Subscribed to group {self.group_id}")

    def connect(self):
        """Establish WebSocket connection"""
        self.ws = websocket.WebSocketApp(
            self.url,
            on_open=self.on_open,
            on_message=self.on_message,
            on_error=self.on_error,
            on_close=self.on_close
        )

        # Run WebSocket in a separate thread
        ws_thread = threading.Thread(target=self.ws.run_forever)
        ws_thread.daemon = True
        ws_thread.start()

        # Wait for connection
        time.sleep(2)

    def send_message(self, message_text):
        """Send a message to the group"""
        if not self.connected:
            print("Not connected to WebSocket")
            return

        payload = json.dumps({
            "message": message_text,
            "groupId": self.group_id
        })

        send_frame = (
            f"SEND\n"
            f"destination:/app/chat.send\n"
            f"content-type:application/json\n"
            f"user-id:{self.user_id}\n\n"
            f"{payload}\x00"
        )

        self.ws.send(send_frame)
        print(f"Sent: {message_text}")

    def disconnect(self):
        """Close WebSocket connection"""
        if self.ws:
            disconnect_frame = "DISCONNECT\n\n\x00"
            self.ws.send(disconnect_frame)
            self.ws.close()


def main():
    # Configuration
    WS_URL = "ws://localhost:8080/ws-native"
    USER_ID = 1
    GROUP_ID = 1

    # Create client
    client = ChatClient(WS_URL, USER_ID, GROUP_ID)

    # Connect to WebSocket
    client.connect()

    # Interactive message sending
    print("\n=== Chat Client Started ===")
    print("Type your message and press Enter to send")
    print("Type 'quit' to exit\n")

    try:
        while True:
            message = input("You: ")

            if message.lower() == 'quit':
                break

            if message.strip():
                client.send_message(message)

    except KeyboardInterrupt:
        print("\nExiting...")
    finally:
        client.disconnect()


if __name__ == "__main__":
    main()