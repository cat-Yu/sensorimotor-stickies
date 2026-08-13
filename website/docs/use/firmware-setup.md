---
sidebar_position: 1
title: Firmware Setup & Flashing
description: " "
---

# Firmware Setup & Flashing
:::tip[Check before you flash firmware]

Switch on the Sticky. 

If you see a **blinking blue light**, firmware is already flashed — skip ahead to **[Using the App](/docs/use/app-usage)**.

If there's no blink, either the firmware hasn't been flashed yet (continue with this guide) or the battery is dead.

:::


If you have physical Stickies but haven't flashed firmware onto them yet, start here. For each Sticky, the firmware only needs to be flashed once, after PCB assembly, over an SWD interface using a pogo-pin probe clip and a J-Link programmer.

:::info[What you'll need]

- A **J-Link programmer** ([J-Link BASE Classic from Segger](https://shop-us.segger.com/product/j%e2%80%91link-base-classic-8-08-00/) or an [SWD Debug Probe compatible with SEGGER J-Link Software](https://a.co/d/0csTYxdW) )
- A [**pogo-pin probe clip**](https://www.adafruit.com/product/5433).
- Male-to-Male DuPont Wires
- Comfort with use command lines — no embedded programming experience required, this guide only uses prebuilt firmware images. Note, the firmware flashing workflow has only been tested on macOS and Linux.
:::


<img
   src={require('@site/static/img/firmware_setup/probe_connection.png').default}
   alt="clip Connection"
   style={{float: 'right', width: '40%', marginLeft: '1.5rem', marginBottom: '1rem'}}
/>
## J-Link Setup
* Install the [J-Link Software and Documentation Pack](https://www.segger.com/downloads/jlink/).
* Connect the [pogo-pin probe clip](https://www.adafruit.com/product/5433) to the J-Link: From left to right as shown in the image (here we show an example with the feedback sticky but the order remains the same for a sensing sticky) below. Use male-to-male DuPont wires to wire `VDD`, `SWDIO`,  `SWDCLK`, `GND` to corresponding pins on the J-Link.

## Flash the Firmware
   <img
     src={require('@site/static/img/firmware_setup/jlink_step1.png').default}
     alt="jlink step 1"
     style={{float: 'right', width: '15%', marginLeft: '1.5rem', marginBottom: '1rem'}}
   />
- Launch `JLinkExe`, from the downloaded [J-Link Software and Documentation Pack](https://www.segger.com/downloads/jlink/).
- Type `connect`. Press the Return key.
- Type `NRF52832_XXAA` to specify the target device. Press the Return key.
   <img
     src={require('@site/static/img/firmware_setup/jlink_step2.png').default}
     alt="Jlink Step2"
     style={{width: '70%'}}
   />
- Type `s` to select SWD.
   <img
     src={require('@site/static/img/firmware_setup/jlink_step3.png').default}
     alt="Jlink Step3"
     style={{display: 'block', width: '35%'}}
   />
- Choose the default speed by pressing the Return key.
   <img
     src={require('@site/static/img/firmware_setup/jlink_step4.png').default}
     alt="Jlink Step4"
     style={{display: 'block', width: '70%'}}
   />
- Type `erase` before each firmware upload. Press the Return key.
   <img
     src={require('@site/static/img/firmware_setup/jlink_step5.png').default}
     alt="Jlink Step5"
     style={{display: 'block', width: '100%'}}
   />
- Wait for `Erasing done` and type `loadfile <filepath.hex>` to upload each hex file (use absolute path) separately. [Sensing sticky firmware binaries](https://github.com/cat-Yu/sensorimotor-stickies/blob/main/firmware/sensing_sticky.hex) and [feedback sticky firmware binaries](https://github.com/cat-Yu/sensorimotor-stickies/blob/main/firmware/feedback_sticky.hex) are available at our [GitHub Repo](https://github.com/cat-Yu/sensorimotor-stickies).
   <img
     src={require('@site/static/img/firmware_setup/jlink_step6_1.png').default}
     alt="Jlink Step6-1"
     style={{display: 'block', width: '100%'}}
   />
- After uploading, type `reset`. Press the Return key.
   <img
     src={require('@site/static/img/firmware_setup/jlink_step7.png').default}
     alt="Jlink Step7"
     style={{display: 'block', width: '70%'}}
   />
- Wait for resets, then type `go`. Press the Return key.
   <img
     src={require('@site/static/img/firmware_setup/jlink_step8.png').default}
     alt="Jlink Step8"
     style={{display: 'block', width: '60%'}}
   />
- You should a few blinking blue lights after `go`. You can check whether the Sticky is properly advertising over BLE using the [nRF Connect mobile app](https://www.nordicsemi.com/Products/Development-tools/nRF-Connect-for-mobile).
   <img
     src={require('@site/static/img/firmware_setup/nrf_connect_example.png').default}
     alt="nRF Connect Screenshot"
     style={{display: 'block', width: '30%'}}
   />


The Sticky is now ready to use! Continue to **[Using the App](/docs/use/app-usage)** to connect them.

:::note
Two role-specific firmware images exist: one shared across all [**sensing** stickies]((https://github.com/cat-Yu/sensorimotor-stickies/blob/main/firmware/sensing_sticky.hex)), one shared across all [**feedback** stickies](https://github.com/cat-Yu/sensorimotor-stickies/blob/main/firmware/feedback_sticky.hex). After firmware flashing, each Sticky advertises with the naming convention `STICKY-XX-XXXXXX`. The middle field identifies the Sticky type: `SENSE` for a sensing Sticky or `FB` for a feedback Sticky. The final six characters are taken from the unique chip identifier and distinguish individual devices.
:::
