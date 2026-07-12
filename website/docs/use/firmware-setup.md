---
sidebar_position: 1
title: Firmware Setup & Flashing
---

# Firmware Setup & Flashing

If you have physical Stickies but haven't flashed firmware onto them yet, start here. Stickies are built around the Nordic nRF52832 Bluetooth Low Energy SoC. Firmware only needs to be flashed once, after PCB assembly, over an SWD interface using a pogo-pin probe clip and a J-Link programmer.

:::info[What you'll need]

- A **J-Link programmer** and a pogo-pin probe clip (no soldering required for flashing itself).
- **VS Code** with the nRF Connect extension and nRF Connect SDK 3.1.1 installed.
- Comfort with a command-line tool (Segger's `JLinkExe`) — no embedded programming experience required, this guide only uses prebuilt firmware images.

:::

## System Setup

1. Install [Visual Studio Code](https://code.visualstudio.com).
2. Install the [J-Link Software and Documentation Package](https://www.segger.com/downloads/jlink/).
3. Install the nRF Connect for VS Code extension:
   - Open VS Code.
   - Go to the Extensions tab in the sidebar and install "nRF Connect for VS Code".
   - Install all required dependencies when prompted.
4. Install the toolchain via nRF Connect:
   - Open the nRF Connect tab in VS Code.
   - Click "Install Toolchain".
5. Install the nRF Connect SDK:
   - In the nRF Connect tab, select "Manage SDK".
   - Install SDK version 3.1.1.
6. Build the application:
   - Select "Open an existing application".
   - Locate the desired application (e.g. `firmware/imu_ble_stream`).
   - Select "Add build configuration" and select the Nordic SoC.
   - Verify that the hex file is generated, and note its path (e.g. `firmware/imu_ble_stream/build/merged.hex`).

## J-Link Setup

7. Connect the pogo pin on the Sticky PCB to the J-Link:
   - Wire `GND`, `SWDCLK`, `SWDIO`, `VDDNRF` to `GND`, `SWDCLK`, `SWDIO`, and the power supply on the J-Link.

## Upload the Firmware

8. Open Segger:
   - Find `JLinkExe` and type `connect`.
   - Type `NRF52832_XXAA`, then type `s`.
   - Type `erase` every time before uploading.
   - Type `loadfile <filepath>` and upload both hex files separately (`uicr_regout0_3v0.hex` and `merged.hex`).
   - Type `reset`, then type `go`.
   - Switch power to the battery — the device is now ready to use.

:::note
Two role-specific firmware images exist: one shared across all **sensing** stickies, one shared across all **feedback** stickies (see [How It Works](/docs/intro#how-it-works)). Make sure you flash the correct one for the sticky type you're building.
:::

Once every Sticky is flashed, continue to **[Using the App](/docs/use/app-usage)** to connect them and run a session.
