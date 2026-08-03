---
sidebar_position: 2
title: Using the App
---

# Using the App

This guide walks through connecting Stickies to the companion app, running a preconfigured task, and building your own task from scratch.

:::tip[Check before you open the app]

Turn on the switch on the Sticky. Make sure you see a **blinking blue light**, which means the firmware is successfully flashed. You can continue with this guide.

If there's no blink, either the firmware hasn't been flashed yet (skip ahead to **[Firmware Setup & Flashing](/docs/use/firmware-setup)**) or the battery is dead.

:::

:::info[App compatibility]

The companion app is currently Android-only. For best Bluetooth reliability, we recommend using an Android phone with Bluetooth 5.3 or newer. Our testing uses a Google Pixel 9A.

:::

## Getting Started

1. Locate the Stickies (yellow for sensing; blue for feedback) and connect them to the batteries (3.7 V, 70 mAh) through the connector.

## Connect to the App

2. Open the Sensorimotor Stickies Android app.
3. For new users, we recommend selecting an existing task instead of creating a new one first. (Example: *Body Balance Sway Correction*.)
4. Select **Start Session**.
![Body Balance Sway step 1](/img/balancesway/balance_sway_step1.png)
5. Turn on one Sticky at a time — the LED should flash blue.
6. Find that Sticky's name on the Device Setup page: `SENSE` for sensing stickies, `FB` for feedback stickies.
![Body Balance Sway step 2](/img/balancesway/balance_sway_step2.png)
7. Select **Assign** and assign that Sticky on the target limb to a body position from the dropdown menu.
![Body Balance Sway step 3](/img/balancesway/balance_sway_step3.png)
8. After assigning it, turn on the next Sticky and repeat the same process. Connecting Stickies one by one helps avoid confusing devices during setup.

:::tip[body attaching guide]

Please refer to **[Attaching to the Body](/docs/use/attaching-to-body)** for guide to attach the Stickies onto your body.

:::

9. Once every Sticky is assigned, select **Continue to Calibration**.
![Body Balance Sway step 4](/img/balancesway/balance_sway_step4.png)

### Calibration (example: Body Balance Sway Correction)

10. Select **Begin Calibration**.
![Body Balance Sway step 5](/img/balancesway/balance_sway_step5.png)
11. Read the on-screen instructions and select **Start**.
![Body Balance Sway step 6](/img/balancesway/balance_sway_step6.png)
12. In this example, stand upright with weight evenly distributed and hold for 3 seconds.
14. Once calibrated, select **Continue to Feedback Setup**.
![Body Balance Sway step 7](/img/balancesway/balance_sway_step7.png)
15. Select a policy — for this task, use the **Default** policy.
![Body Balance Sway step 8](/img/balancesway/balance_sway_step8.png)
16. Select **Start Session**, then **Start**, to begin the task. You should feel vibration feedback when the body is balanced.
![Body Balance Sway step 9](/img/balancesway/balance_sway_step9.png)

## Customization

### Create a Customized Task

1. Select the **+** icon in the top-right corner of the Tasks menu.
2. Enter a task name and description.
3. Select **Add Metric** to add a measurement type:
   - **Joint Angle** — the angle between two body segments.
   - **Segment Tracking** — orientation, angular velocity, and linear acceleration of a single segment.
   - **Tactile Pressure** — pressure and its distribution from a tactile patch.
4. Select the target body placement, then select **Add This Metric**.
5. Review the "Required Sensors" for your selection, and prepare the sensing Stickies you'll need before the next step.
6. Enter a calibration instruction.
7. Select a hold duration for the calibration setup.
8. Save, then create a feedback policy.

### Create a Customized Policy
9. Select **Create Policy**.
10. Enter a policy name and description.
11. Under the Target menu, define the range, default value, and tolerance for the metric.
12. **Advanced — Custom States**: define custom metric conditions, combining sensing states with AND/OR.
13. **Advanced — Custom Feedback Patterns**: beyond the defaults (single tap, double tap, etc.), define custom vibration duration and count.
14. Add rules — select the condition that should trigger feedback.
15. Save the feedback policy. The task is now ready to use.
