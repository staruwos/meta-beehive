import paho.mqtt.client as mqtt
import json

devices = set()

def on_message(client, userdata, msg):
    devices.add(msg.topic)
    # Get Pi Temp (Specific to Linux/Pi)
    with open("/sys/class/thermal/thermal_zone0/temp", "r") as f:
        temp = int(f.read()) / 1000

    status = {"temp": temp, "devices": list(devices)}
    with open("/usr/share/nginx/html/data.json", "w") as f:
        json.dump(status, f)

client = mqtt.Client()
client.on_message = on_message
client.connect("localhost", 1883, 60)
client.subscribe("nodes/+")
client.loop_forever()
