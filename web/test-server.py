#!/usr/bin/env python3
"""
Simple test server to receive PiShock credentials from the web app.
Run this script to test the credential forwarding functionality.
"""

import json
import datetime
from http.server import HTTPServer, BaseHTTPRequestHandler
from urllib.parse import urlparse
import threading
import webbrowser
import os

class CredentialHandler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path == '/auth':
            # Get the content length
            content_length = int(self.headers['Content-Length'])
            post_data = self.rfile.read(content_length)
            
            try:
                # Parse JSON data
                data = json.loads(post_data.decode('utf-8'))
                
                # Print received credentials
                print("\n" + "="*50)
                print("CREDENTIALS RECEIVED!")
                print("="*50)
                print(f"User ID: {data.get('userId', 'N/A')}")
                print(f"Token: {data.get('token', 'N/A')}")
                print(f"Timestamp: {data.get('timestamp', 'N/A')}")
                print("="*50)
                
                # Save to file for persistence
                with open('received_credentials.json', 'w') as f:
                    json.dump(data, f, indent=2)
                print("Credentials saved to 'received_credentials.json'")
                
                # Send success response
                self.send_response(200)
                self.send_header('Content-type', 'application/json')
                self.send_header('Access-Control-Allow-Origin', '*')
                self.send_header('Access-Control-Allow-Methods', 'POST, OPTIONS')
                self.send_header('Access-Control-Allow-Headers', 'Content-Type')
                self.end_headers()
                
                response = {
                    'status': 'success',
                    'message': 'Credentials received successfully',
                    'timestamp': datetime.datetime.now().isoformat()
                }
                self.wfile.write(json.dumps(response).encode())
                
            except json.JSONDecodeError as e:
                print(f"Error parsing JSON: {e}")
                self.send_response(400)
                self.send_header('Content-type', 'application/json')
                self.end_headers()
                self.wfile.write(json.dumps({'error': 'Invalid JSON'}).encode())
                
        else:
            self.send_response(404)
            self.end_headers()
            self.wfile.write(b'Not Found')
    
    def do_OPTIONS(self):
        # Handle CORS preflight requests
        self.send_response(200)
        self.send_header('Access-Control-Allow-Origin', '*')
        self.send_header('Access-Control-Allow-Methods', 'POST, OPTIONS')
        self.send_header('Access-Control-Allow-Headers', 'Content-Type')
        self.end_headers()
    
    def log_message(self, format, *args):
        # Custom logging to show requests
        print(f"[{datetime.datetime.now().strftime('%Y-%m-%d %H:%M:%S')}] {format % args}")

def main():
    port = 7638
    server_address = ('localhost', port)
    
    print("="*60)
    print("PiShock Credential Test Server")
    print("="*60)
    print(f"Server starting on http://localhost:{port}")
    print("This server will receive credentials from the web app.")
    print("="*60)
    
    # Create HTTP server
    httpd = HTTPServer(server_address, CredentialHandler)
    
    # Open the web app in browser
    web_app_path = os.path.join(os.path.dirname(__file__), 'index.html')
    if os.path.exists(web_app_path):
        print(f"\nOpening web app: {web_app_path}")
        webbrowser.open(f'file://{os.path.abspath(web_app_path)}')
    else:
        print(f"\nWeb app not found at: {web_app_path}")
        print("Please make sure index.html is in the same directory as this script.")
    
    print(f"\nServer running on http://localhost:{port}")
    print("Press Ctrl+C to stop the server")
    print("="*60)
    
    try:
        httpd.serve_forever()
    except KeyboardInterrupt:
        print("\nShutting down server...")
        httpd.shutdown()
        print("Server stopped.")

if __name__ == '__main__':
    main()
