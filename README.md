This README file contains information on the contents of the meta-beehive layer.

Please see the corresponding sections below for details.

Dependencies
============

  URI: git://git.yoctoproject.org/poky
  branch: scarthgap (or your specific Yocto version)

  URI: git://git.yoctoproject.org/meta-raspberrypi
  branch: scarthgap

  URI: git://git.openembedded.org/meta-openembedded
  layers: meta-oe, meta-python, meta-networking, meta-webserver
  branch: scarthgap

Patches
=======

Please submit any patches against the meta-beehive layer to the maintainer:

Maintainer: [staruwos] <[juliotrasferetti@gmail.com]>

Table of Contents
=================

  I. Adding the meta-beehive layer to your build
 II. Description and Usage


I. Adding the meta-beehive layer to your build
=================================================

Run 'bitbake-layers add-layer meta-beehive'

II. Description and Usage
=========================

This layer configures a Raspberry Pi 3B+ as a specialized MQTT visualization server. It integrates an MQTT broker, a web server, and a custom Python backend to display connected IoT devices as "bees" in a web interface.

Architecture
------------
1. **MQTT Broker (Mosquitto)**: Accepts connections on port 1883.
2. **Backend (Beehive Bridge)**: A systemd service (`beehive-bridge`) running a Python script that:
   - Subscribes to the `nodes/#` topic.
   - Reads the Raspberry Pi CPU temperature.
   - Persists the device state to `/var/www/localhost/html/data.json`.
3. **Frontend (Nginx)**: Serves a custom dashboard (`index.html`) that visualizes the JSON data.

Configuration
-------------
To include this layer in your image, add the following to your `local.conf`:

    IMAGE_INSTALL:append = " beehive-web"

Build Instructions
------------------
This layer is compatible with `core-image-minimal` if the necessary packages are added to `local.conf`.

    bitbake core-image-minimal

Testing the System
------------------
Once the Raspberry Pi is booted, you can test the visualization using `mosquitto_pub` from the Pi or any networked computer.

1. **Initialize/Start the System:**
   mosquitto_pub -h <PI_IP_ADDRESS> -t "nodes/init" -m "start"

2. **Simulate a Device (Spawn a Bee):**
   mosquitto_pub -h <PI_IP_ADDRESS> -t "nodes/sensor_01" -m "ping"

3. **View Dashboard:**
   Open a web browser and navigate to: http://<PI_IP_ADDRESS>/
