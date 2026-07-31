---
sidebar_position: 1
title: Firmware Setup & Flashing
---

# Firmware Setup & Flashing

If you have physical Stickies but haven't flashed firmware onto them yet, start here. 

:::tip[Check before you flash]

Turn on the switch on the Sticky. If you see a **blinking blue light**, firmware is already flashed — skip ahead to **[Using the App](/docs/use/app-usage)**.

If there's no blink, either the firmware hasn't been flashed yet (continue with this guide) or the battery is dead.

:::

Stickies are built around the Nordic nRF52832 Bluetooth Low Energy SoC. Firmware only needs to be flashed once, after PCB assembly, over an SWD interface using a pogo-pin probe clip and a J-Link programmer.

:::info[What you'll need]

- A **J-Link programmer** ([J-Link BASE Classic from Segger](https://shop-us.segger.com/product/j%e2%80%91link-base-classic-8-08-00/)) and a **pogo-pin probe clip** ([Amazon link](https://www.amazon.com/dp/B0BYSRSZPC?ref=ppx_yo2ov_dt_b_fed_asin_title); if either product is unavailable, search Amazon for an equivalent J-Link programmer or pogo-pin/SWD probe clip).
- **VS Code** with the nRF Connect extension and nRF Connect SDK 3.1.1 installed.
- Comfort with a command-line tool (Segger's `JLinkExe`) — no embedded programming experience required, this guide only uses prebuilt firmware images.

:::

:::caution[Platform note]
The firmware flashing workflow has only been tested on macOS and Linux. Windows may work with the same Nordic and Segger tools, but we have not validated it.
:::

## System Setup

1. Install [Visual Studio Code](https://code.visualstudio.com).
2. Install the [J-Link Software and Documentation Package](https://www.segger.com/downloads/jlink/).

## J-Link Setup

3. Connect the pogo pin on the Sticky PCB to the J-Link:
   - Wire `GND`, `SWDCLK`, `SWDIO`, `VDDNRF` to `GND`, `SWDCLK`, `SWDIO`, and the power supply on the J-Link.
![Connection Overview](/img/firmware_setup/connection_overview.png)
![Jlink Connection](/img/firmware_setup/jlink_connection.png)
![clip Connection](/img/firmware_setup/clip_connection.png)

## Upload the Firmware

4. Open the Segger J-Link command-line tool:
   - Launch `JLinkExe`.
   ![Jlink Step1](/img/firmware_setup/jlink_step1.png)
   - At each prompt, type the command shown below and press the Return key.
   - Type `connect` then type `NRF52832_XXAA` to specify the target device
   ![Jlink Step2](/img/firmware_setup/jlink_step2.png)
   - Type `s` for the target interface.
   ![Jlink Step3](/img/firmware_setup/jlink_step3.png)
   - Choose the default speed by pressing the Return key.
   ![Jlink Step4](/img/firmware_setup/jlink_step4.png)
   - Type `erase` before each firmware upload.
   ![Jlink Step5](/img/firmware_setup/jlink_step5.png)
   - Wait for `Erasing done` and type `loadfile <filepath>` to upload each hex file separately (`uicr_regout0_3v0.hex` and `merged.hex`).
   ![Jlink Step6-1](/img/firmware_setup/jlink_step6_1.png)
   ![Jlink Step6-2](/img/firmware_setup/jlink_step6_2.png)
   - After uploading, type `reset`, then type `go`.
   ![Jlink Step7](/img/firmware_setup/jlink_step7.png)
   - Wait for resets, then type `go`.
   ![Jlink Step8](/img/firmware_setup/jlink_step8.png)
   - You can check whether the Sticky is advertising over BLE using the [nRF Connect mobile app](https://www.nordicsemi.com/Products/Development-tools/nRF-Connect-for-mobile).
   ![nRF Connect Screenshot](/img/firmware_setup/nrf_connect_example.png)
   - Switch power to the battery — the device is now ready to use.

:::note
Two role-specific firmware images exist: one shared across all **sensing** stickies, one shared across all **feedback** stickies (see [How It Works](/docs/intro#how-it-works)). Make sure you flash the correct one for the sticky type you're building.

After flashing, each Sticky advertises with the naming convention `STICKY-XX-XXXXXX`. The middle field identifies the Sticky type: `FB` for a feedback Sticky or `SENSE` for a sensing Sticky. The final six characters are taken from the unique chip identifier and distinguish individual devices.
:::

Once every Sticky is flashed, continue to **[Using the App](/docs/use/app-usage)** to connect them and run a session.
