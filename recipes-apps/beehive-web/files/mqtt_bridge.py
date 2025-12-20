import paho.mqtt.client as mqtt
import json
import os

# Placeholder - will be replaced by the recipe sed command
JSON_PATH = "/var/www/localhost/html/data.json"

# GLOBAL STATE
devices = set()

def load_initial_state():
    """Load existing devices from data.json so we don't lose them on reboot"""
    global devices
    if os.path.exists(JSON_PATH):
        try:
            with open(JSON_PATH, "r") as f:
                data = json.load(f)
                # Load previous devices into our set
                for d in data.get("devices", []):
                    devices.add(d)
                print(f"Restored {len(devices)} devices.")
        except Exception as e:
            print(f"Could not load previous state: {e}")

def save_state(temp):
    """Save current state to JSON and fix permissions"""
    status = {"temp": temp, "devices": list(devices)}

    try:
        # Write to temp file first to avoid corruption
        tmp_path = JSON_PATH + ".tmp"
        with open(tmp_path, "w") as f:
            json.dump(status, f)

        # Atomic move
        os.rename(tmp_path, JSON_PATH)

        # Ensure Nginx can read it (rw-r--r--)
        os.chmod(JSON_PATH, 0o644)
    except Exception as e:
        print(f"Error saving data: {e}")

def on_message(client, userdata, msg):
    print(f"Message received: {msg.topic}")
    devices.add(msg.topic)

    # Safe temperature reading
    try:
        with open("/sys/class/thermal/thermal_zone0/temp", "r") as f:
            temp = int(f.read()) / 1000
    except:
        temp = 0 # Fallback if sensor fails

    save_state(temp)

# Main Execution
load_initial_state()

# The recipe will patch this line to: mqtt.Client(mqtt.CallbackAPIVersion.VERSION2)
client = mqtt.Client()

client.on_message = on_message
client.connect("localhost", 1883, 60)
client.subscribe("nodes/+")
client.loop_forever()
