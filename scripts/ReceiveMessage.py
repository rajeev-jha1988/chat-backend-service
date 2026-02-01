import websocket
import time
import threading


class ChatReceiver:
    def __init__(self, url, group_id,user_id):
        self.url = url
        self.group_id = group_id
        self.user_id = user_id
        self.ws = None
        self.connected = False

    def on_message(self, ws, message):
        """Handle incoming messages"""
        print(f"\n[Received]: {message}")

    def on_error(self, ws, error):
        """Handle errors"""
        print(f"[Error]: {error}")

    def on_close(self, ws, close_status_code, close_msg):
        """Handle connection close"""
        print("[Connection closed]")
        self.connected = False

    def on_open(self, ws):
        """Handle connection open"""
        print(f"[Connected to WebSocket - Listening to group {self.group_id}]")
        self.connected = True

        # Send STOMP CONNECT frame
        #connect_frame = f"CONNECT\naccept-version:1.2\nhost:/\nuser-id:2\n\n\x00"
        connect_frame = f"CONNECT\naccept-version:1.2\nhost:localhost\nuser-id:{self.user_id}\nheart-beat:10000,10000\n\n\x00"
        ws.send(connect_frame)

    # Start a background thread to send heartbeats (\n) every 8 seconds
        def send_heartbeat():
            while self.connected:
                time.sleep(8)
                if self.ws: self.ws.send("\n")

        threading.Thread(target=send_heartbeat, daemon=True).start()

        time.sleep(0.5)

        # Subscribe to group messages
        subscribe_frame = f"SUBSCRIBE\nid:sub-0\ndestination:/user/queue/messages\n\n\x00"
        #subscribe_frame = f"SUBSCRIBE\nid:sub-0\ndestination:/queue/messages\n\n\x00"
        #subscribe_frame = f"SUBSCRIBE\nid:sub-0\ndestination:/queue/messages-user{self.user_id}\n\n\x00"
        ws.send(subscribe_frame)
        print(f"[Subscribed to /user/queue/messages]")
        print("[Waiting for messages... Press Ctrl+C to exit]\n")

    def start(self):
        """Start receiving messages"""
        self.ws = websocket.WebSocketApp(
            self.url,
            on_open=self.on_open,
            on_message=self.on_message,
            on_error=self.on_error,
            on_close=self.on_close
        )

        # Run WebSocket (blocking)
        self.ws.run_forever()

    def stop(self):
        """Stop receiving messages"""
        if self.ws:
            disconnect_frame = "DISCONNECT\n\n\x00"
            self.ws.send(disconnect_frame)
            self.ws.close()


def main():
    # Configuration
    WS_URL = "ws://localhost:8080/ws-native"
    GROUP_ID = 1
    USER_ID = 2

    # Create receiver
    receiver = ChatReceiver(WS_URL, GROUP_ID,USER_ID)

    print("=== Chat Receiver Started ===")
    print(f"Connecting to: {WS_URL}")
    print(f"Group ID: {GROUP_ID}\n")
    print(f"USER ID: {USER_ID}\n")

    try:
        receiver.start()
    except KeyboardInterrupt:
        print("\n\n[Shutting down...]")
        receiver.stop()


if __name__ == "__main__":
    main()