---
sidebar_position: 2
title: Reference Implementations
description: " "
---

# Reference Implementations

Two existing Android apps show how to build on top of the [BLE API](/docs/develop/ble-api). Both will be published in this repository.

## Sensorimotor Stickies (companion app)

The full companion app described in [Using the App](/docs/use/app-usage): task authoring, device setup, calibration, feedback-policy authoring, and session running, built in Kotlin with Jetpack Compose. This is the reference implementation of the [body-centered configuration model](/docs/intro#three-layers) (Task → Feedback Policy → Session Config) on top of the raw sensing/feedback BLE services.

## TactileVis

A lighter-weight Android app focused specifically on visualizing live tactile-sensing data (the 8×8 pressure matrix streamed from a sensing sticky's tactile extension) — a good starting point if you only need to read raw sensor data rather than the full task/policy/calibration workflow.

:::caution[Coming soon]
Both apps currently live in this project's private working repository and will be published here once the codebase migration is complete.
:::
