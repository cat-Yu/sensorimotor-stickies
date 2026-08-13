---
sidebar_position: 2
title: Using the App
description: " "
toc_max_heading_level: 4
---

# Using the App

Two Android apps are available for Stickies, both distributed as APKs from our [GitHub repo](https://github.com/cat-Yu/sensorimotor-stickies) rather than the Play Store:
- the **[Companion App](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/SensorimotorStickies/apk)** — the full-featured app for running preconfigured tasks or building your own, with reconfigurable sensing and feedback policies; and
- the **[Debugger App](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/StickyDebugger/apk)** — a lightweight tool for quick sensing signal visualization and vibrotactile control testing/debugging. It doesn't have the Companion App's reconfigurable task/policy system.

:::info[App compatibility]
Both apps are currently Android-only. For best Bluetooth reliability, we recommend using an Android phone with Bluetooth 5.3 or newer. Our testing uses a Google Pixel 9A.
:::

## Installing an APK

Neither app is published on the Play Store, so install by sideloading the APK directly:
- On your Android phone, open the app's APKs folder on GitHub ([Companion App](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/SensorimotorStickies/apk) or [Debugger App](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/StickyDebugger/apk)), tap the `.apk` file to open its page, then use the download button (or **View raw**) to download it.
- Open the downloaded file. If prompted, allow installation from this source under Settings.
- Tap **Install**.
- Grant Bluetooth and location permissions when the app first asks for them.

## Companion App

The Companion App is the full-featured app for connecting to Stickies, running preconfigured tasks, and building your own tasks from scratch. For a brief walkthrough (1:50–3:12) covering connecting to Stickies through running a session, see [this video](https://youtu.be/52ZLJSC1YV0).

Get the Stickies (yellow for sensing, blue for feedback) ready and connect them to the [batteries](https://www.digikey.com/en/products/detail/tinycircuits/ASR00011/8680975). Leave the switches off.

### Connect to the App

- Open the Sensorimotor Stickies Android app.
- For new users, we recommend selecting an existing task instead of creating a new one first. (Example: *Body Balance Sway Correction*.)
- Select **Start Session**.
   <img
     src={require('@site/static/img/balancesway/balance_sway_step1.png').default}
     alt="Body Balance Sway step 1"
     style={{display: 'block', width: '50%'}}
   />
- Turn on one Sticky at a time — the LED should blink blue.
- Find that Sticky's name on the Device Setup page: `SENSE` for sensing stickies, `FB` for feedback stickies.
   <img
     src={require('@site/static/img/balancesway/balance_sway_step2.png').default}
     alt="Body Balance Sway step 2"
     style={{display: 'block', width: '50%'}}
   />
- Select **Assign** and assign that Sticky on the target limb to a body position from the dropdown menu.
   <img
     src={require('@site/static/img/balancesway/balance_sway_step3.png').default}
     alt="Body Balance Sway step 3"
     style={{display: 'block', width: '50%'}}
   />
- After assigning it, turn on the next Sticky and repeat the same process. Connecting Stickies one by one helps avoid confusing devices during setup.

:::tip[body attaching guide]

Please refer to **[Attaching to the Body](/docs/use/attaching-to-body)** for guide to attach the Stickies onto your body.

:::

- Once every Sticky is assigned, select **Continue to Calibration**.
   <img
     src={require('@site/static/img/balancesway/balance_sway_step4.png').default}
     alt="Body Balance Sway step 4"
     style={{display: 'block', width: '50%'}}
   />

#### Calibration (example: Body Balance Sway Correction)

- Select **Begin Calibration**.
    <img
      src={require('@site/static/img/balancesway/balance_sway_step5.png').default}
      alt="Body Balance Sway step 5"
      style={{display: 'block', width: '50%'}}
    />
- Read the on-screen instructions and select **Start**.
    <img
      src={require('@site/static/img/balancesway/balance_sway_step6.png').default}
      alt="Body Balance Sway step 6"
      style={{display: 'block', width: '50%'}}
    />
- In this example, stand upright with weight evenly distributed and hold for 3 seconds.
- Once calibrated, select **Continue to Feedback Setup**.
    <img
      src={require('@site/static/img/balancesway/balance_sway_step7.png').default}
      alt="Body Balance Sway step 7"
      style={{display: 'block', width: '50%'}}
    />
- Select a policy — for this task, use the **Default** policy.
    <img
      src={require('@site/static/img/balancesway/balance_sway_step8.png').default}
      alt="Body Balance Sway step 8"
      style={{display: 'block', width: '50%'}}
    />
- Select **Start Session**, then **Start**, to begin the task. You should feel vibration feedback when the body is balanced.
    <img
      src={require('@site/static/img/balancesway/balance_sway_step9.png').default}
      alt="Body Balance Sway step 9"
      style={{display: 'block', width: '50%'}}
    />

### Customization

#### Create a Customized Task

- Select the **+** icon in the top-right corner of the Tasks menu.
- Enter a task name and description.
- Select **Add Metric** to add a measurement type:
   - **Joint Angle** — the angle between two body segments.
   - **Segment Tracking** — orientation, angular velocity, and linear acceleration of a single segment.
   - **Tactile Pressure** — pressure and its distribution from a tactile patch.
- Select the target body placement, then select **Add This Metric**.
- Review the "Required Sensors" for your selection, and prepare the sensing Stickies you'll need before the next step.
- Enter a calibration instruction.
- Select a hold duration for the calibration setup.
- Save, then create a feedback policy.

#### Create a Customized Policy
- Select **Create Policy**.
- Enter a policy name and description.
- Under the Target menu, define the range, default value, and tolerance for the metric.
- **Advanced — Custom States**: define custom metric conditions, combining sensing states with AND/OR.
- **Advanced — Custom Feedback Patterns**: beyond the defaults (single tap, double tap, etc.), define custom vibration duration and count.
- Add rules — select the condition that should trigger feedback.
- Save the feedback policy. The task is now ready to use.

## Debugger App

The Debugger App is a lightweight BLE tool for quickly visualizing sensing signals (IMU and tactile) and testing vibrotactile feedback commands — useful for hardware bring-up and debugging. It doesn't have the Companion App's reconfigurable task and feedback policy system, so it's not meant for running actual training sessions; use the Companion App above for that.

The entire implementation for the Debugger App is open source: see the [StickyDebugger source](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/StickyDebugger) on GitHub.
