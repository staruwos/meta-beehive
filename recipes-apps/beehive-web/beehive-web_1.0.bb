SUMMARY = "Beehive MQTT Visualizer Backend"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://mqtt_bridge.py \
           file://beehive-bridge.service"

S = "${WORKDIR}"

inherit systemd

SYSTEMD_SERVICE:${PN} = "beehive-bridge.service"
SYSTEMD_AUTO_ENABLE = "enable"

# The web root for Nginx on Yocto
WEB_ROOT = "/var/www/localhost/html"

do_install() {
    # 1. Install the bridge script
    install -d ${D}/usr/bin
    install -m 0755 mqtt_bridge.py ${D}/usr/bin/

    # --- AUTOMATIC PATCHING ---
    # Fix 1: Ensure script writes to the correct Nginx web root
    sed -i "s|JSON_PATH = .*|JSON_PATH = \"${WEB_ROOT}/data.json\"|g" ${D}/usr/bin/mqtt_bridge.py

    # Fix 2: Patch Paho MQTT to use Version 2 API (Fixes crash on start)
    sed -i "s|client = mqtt.Client()|client = mqtt.Client(mqtt.CallbackAPIVersion.VERSION2)|g" ${D}/usr/bin/mqtt_bridge.py
    # --------------------------

    # 2. Install the systemd service file
    install -d ${D}${systemd_system_unitdir}
    install -m 0644 ${WORKDIR}/beehive-bridge.service ${D}${systemd_system_unitdir}
}

RDEPENDS:${PN} = "python3-paho-mqtt python3-json python3-core"

FILES:${PN} += "/usr/bin/mqtt_bridge.py"
