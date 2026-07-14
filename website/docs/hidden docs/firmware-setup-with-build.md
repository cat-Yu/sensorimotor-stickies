---
sidebar_position: 1
title: Firmware Setup & Flashing
---

# Firmware Setup & Flashing

If you have physical Stickies but haven't flashed firmware onto them yet, start here. Stickies are built around the Nordic nRF52832 Bluetooth Low Energy SoC. Firmware only needs to be flashed once, after PCB assembly, over an SWD interface using a pogo-pin probe clip and a J-Link programmer.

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
3. Install the [nRF Connect for VS Code](https://www.nordicsemi.com/Products/Development-tools/nRF-Connect-for-VS-Code) extension:
   - Open VS Code.
   - Go to the Extensions tab in the sidebar and install "nRF Connect for VS Code".
   - Install all required dependencies when prompted.
4. Install the toolchain via nRF Connect:
   - Open the nRF Connect tab in VS Code, select "Manage toolchains".
   ![Install toolchain step 1](/img/toolchain_step1.png)
   - Click "Install Toolchain".
   ![Install toolchain step 2](/img/toolchain_step2.png)
5. Install the nRF Connect SDK:
   - In the nRF Connect tab, select "Manage SDK".
   ![Install SDK step 1](/img/SDK_step1.png)
   - Install SDK version 3.1.1.
   ![Install SDK step 2](/img/SDK_step2.png)
6. Build the application:
   - Select "Open an existing application".
   ![Build instruction step 1](/img/build_instruction_step1.png)
   - Locate the locate the sensing firmware/feedback firmware (e.g. `firmware/imu_ble_stream`).
   - Select "Add build configuration" and select the Nordic SoC, the select "Generate and Build".
   ![Build instruction step 2](/img/build_instruction_step2.png)
   ![Build instruction step 3](/img/build_instruction_step3.png)
   - Verify that the hex file is generated, and note its path (e.g. `firmware/imu_ble_stream/build/merged.hex`).
   ![Hex file example](/img/hex_file_example.png)

## J-Link Setup

7. Connect the pogo pin on the Sticky PCB to the J-Link:
   - Wire `GND`, `SWDCLK`, `SWDIO`, `VDDNRF` to `GND`, `SWDCLK`, `SWDIO`, and the power supply on the J-Link.
![Jlink wire connection](/img/jlink_connection_placeholder.png)
![PCB to clip connection](/img/clip_connection_placeholder.png)

## Upload the Firmware

8. Open the Segger J-Link command-line tool:
   - Launch `JLinkExe`.
   - At each prompt, type the command shown below and press the Return key.
   - Type `connect`.
   - Type `NRF52832_XXAA`, then type `s`.
   - Choose the default speed by press the Return key.
   - Type `erase` before each firmware upload.
   - Type `loadfile <filepath>` to upload each hex file separately (`uicr_regout0_3v0.hex` and `merged.hex`).
   - Type `reset`, then type `go`.
   ![JLinkExe Terminal](/img/jlinkexe_terminal_placeholder.png)
   - You can check whether the Sticky is advertising over BLE using the [nRF Connect mobile app](https://www.nordicsemi.com/Products/Development-tools/nRF-Connect-for-mobile).
   ![nRF Connect Screenshot](/img/nrf_connect_example.png)
   - Switch power to the battery — the device is now ready to use.

:::note
Two role-specific firmware images exist: one shared across all **sensing** stickies, one shared across all **feedback** stickies (see [How It Works](/docs/intro#how-it-works)). Make sure you flash the correct one for the sticky type you're building.

After flashing, each Sticky advertises with the naming convention `STICKY-XX-XXXXXX`. The middle field identifies the Sticky type: `FB` for a feedback Sticky or `SENSE` for a sensing Sticky. The final six characters are taken from the unique chip identifier and distinguish individual devices.
:::

Once every Sticky is flashed, continue to **[Using the App](/docs/use/app-usage)** to connect them and run a session.
