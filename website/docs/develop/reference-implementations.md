---
sidebar_position: 2
title: Reference Implementations
description: " "
---

# Reference Implementations

We have one open-source reference implementation built on the [BLE API](/docs/develop/ble-api): the [StickyDebugger app](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/StickyDebugger), a reference to look at for BLE integration patterns.

## StickyDebugger

A lightweight BLE characterization tool built in Kotlin with Jetpack Compose (MVVM, no DI framework). It connects to multiple sensing and feedback stickies at once and:
- streams and visualizes live IMU and tactile data
- sends vibrotactile motor commands for testing
- measures end-to-end latency (min-offset tracking and RTT echo ping) and packet loss
- logs session data to CSV

See [Debugger App](/docs/use/app-usage#debugger-app) for how to install and use it, or browse the [source](https://github.com/cat-Yu/sensorimotor-stickies/tree/main/app/StickyDebugger) directly.
