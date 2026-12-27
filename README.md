# Godot Mobile WebView

**A WebView plugin for Godot 4 on Android.** It opens HTML pages stored inside your game, on top of the game, and passes messages between JavaScript and GDScript. Use it to build menus, shops, inventories, dialogue, mini-games, rich text or whole HTML5 screens with HTML, CSS and JavaScript in a Godot mobile game.

It uses the Android System WebView that is already on the phone, so it adds no browser engine to your APK, and local pages need no internet connection.

> **Platforms:** Android only. iOS is planned but **not available yet**. For desktop, see [Godot WRY](https://github.com/doceazedo/godot_wry): messages have the same form, so one page can work with both.
>
> **Status:** 0.1.0, early version. Tested on an emulator with Android 14 (WebView 113), not yet on a real phone.

## Features

- Open local `res://` HTML pages full screen over a Godot game, offline.
- Two-way JavaScript bridge: `window.ipc.postMessage()` to GDScript signals, and `postMessage()` back to the page.
- Run JavaScript from GDScript with `eval()`.
- `fetch`, `localStorage`, images and audio work, because pages are served from a secure `https://` address instead of `file://`.
- Sounds and timers of the page pause when the player leaves the app and go on when they return.
- The Android Back button is reported to the game instead of quitting it.
- Frozen or crashed pages do not take the game down: the game gets a signal and can close or replace the page.
- Pages can read only their own folder, and other websites cannot be opened in them.
- An export plugin puts the page files into the APK unchanged.

## Requirements

| To use it in a game | |
| --- | --- |
| Godot | 4.8 |
| Android | 7.0 (API 24) or newer. Noticing frozen pages needs Android 10 (API 29) |
| On the device | Android System WebView, which most phones have. Without it the game gets `page_failed` |
| Export | Gradle build turned on, with the Android build template installed |

| To build the plugin | |
| --- | --- |
| JDK | 17 |
| Android SDK | `platforms;android-36` and `build-tools;36.1.0` |
| Environment | `JAVA_HOME` and `ANDROID_HOME` set |

## Installation

1. Get the addon: run `./gradlew :plugin:buildAddon`, which writes it to `build/addons/mobile_webview/`.
2. Copy the `mobile_webview` folder into the `addons/` folder of your game, so that you have `res://addons/mobile_webview/plugin.cfg`.
3. Turn on **Mobile WebView** in Project > Project Settings > Plugins.
4. Install the Android build template with Project > Install Android Build Template, and turn on **Use Gradle Build** in the Android export preset.
5. Put your page in its own folder, for example `res://my_page/`, with an empty file named `.gdignore` in it. Godot then leaves the files alone.
6. Add that folder to Project Settings > Mobile Webview > **Page Folders**. The export copies its files into the game unchanged.

If you do not want a `.gdignore` file, for example because another platform needs the folder too, exclude the folder in the Android export preset instead. Otherwise Godot adds its own converted copies as well.

## Quick start

`res://my_page/index.html`

```html
<!DOCTYPE html>
<html>
<body>
	<p id="answer">Waiting for Godot</p>
	<button onclick="send({ type: 'hello' })">Say hello</button>
	<button onclick="send({ type: 'close' })">Close</button>
	<script>
		const send = message => window.ipc.postMessage(JSON.stringify(message));

		document.addEventListener('message', event => {
			document.getElementById('answer').textContent = event.detail;
		});
	</script>
</body>
</html>
```

A script on any node of the game:

```gdscript
extends Node

var web_view: Object


func _ready() -> void:
	if not Engine.has_singleton("MobileWebView"):
		return
	web_view = Engine.get_singleton("MobileWebView")
	web_view.connect("ipc_message", _on_message)
	web_view.connect("page_failed", func(reason: String) -> void: push_warning(reason))
	web_view.connect("back_pressed", func() -> void: web_view.call("close"))
	web_view.call("open", "res://my_page/index.html")


func _on_message(text: String) -> void:
	var message: Dictionary = JSON.parse_string(text)
	match message["type"]:
		"hello":
			web_view.call("postMessage", "Hello from Godot!")
		"close":
			web_view.call("close")
```

`Engine.has_singleton("MobileWebView")` is false in the editor and on every platform other than Android. Handle `back_pressed`: while a page is open, the Back button does nothing else.

## API

### Methods

| Method | What it does |
| --- | --- |
| `open(url)` | Opens a `res://` page over the whole game. A page that is already open is closed first, and none of its signals arrive after this call |
| `postMessage(text)` | Sends text to the page |
| `eval(code)` | Runs JavaScript in the page |
| `ask(text, yes, no)` | Shows a question with two buttons over the page. Works even when the page is frozen. Asking the same again while the question is open changes nothing |
| `stopAsking()` | Takes the question away without an answer |
| `close()` | Closes the page and frees it. None of its signals arrive after this call |

### Signals

| Signal | When |
| --- | --- |
| `ipc_message(text)` | The page sent text |
| `page_load_finished(url)` | The page has loaded. Moving inside the page, for example to `#log`, does not count |
| `page_failed(reason)` | The page is missing, Android stopped it, or the device has no working WebView. The page is already closed |
| `page_unresponsive` | The player touched the page and it did not react for about 5 seconds. Comes again while that lasts. Needs Android 10 or newer |
| `page_responsive` | The page reacts again |
| `question_answered(is_yes)` | The player answered `ask`. Closing the question with Back or by touching beside it counts as no |
| `back_pressed` | The player pressed Back while a page is open or about to open. The game decides what happens |

### In the page (JavaScript)

| | |
| --- | --- |
| Send to Godot | `window.ipc.postMessage(text)`. It exists before the first script of the page runs |
| Receive from Godot | `document.addEventListener('message', event => event.detail)` |

The page can read only files in its own folder and below. Links and frames to other websites do not open, but frames made by the page itself (`blob:`, `data:`) do. A form sent to another website closes the page with `page_failed`.

## Handling a frozen page

A slow phone looks the same as a frozen page, so the plugin never closes a page by itself. Ask the player instead:

```gdscript
web_view.connect("page_unresponsive", func() -> void: web_view.call("ask", "The page does not answer.", "Leave", "Wait"))
web_view.connect("page_responsive", func() -> void: web_view.call("stopAsking"))
web_view.connect("question_answered", func(is_leaving: bool) -> void: if is_leaving: web_view.call("close"))
```

## Questions

**Can it open a website such as `https://example.com`?** No. It only opens pages stored inside the game. This keeps websites from sending messages to your game.

**Can I show a WebView in a part of the screen or on a 3D object?** No. A page always covers the whole screen, one page at a time.

**Does it work in the Godot editor or on Windows, macOS and Linux?** No. Use [Godot WRY](https://github.com/doceazedo/godot_wry) there; the same page works with both.

**Does the game need the `INTERNET` permission?** Not for local pages.

**How do I debug the page?** Export a debug build, connect the phone with USB and open `chrome://inspect` in Chrome on the computer. While it is connected, Android does not report a frozen page.

**Can I encrypt my game?** Yes, but not the pages. Leave Encrypt Index off and exclude the page folders from the encryption filters. The export shows an error when a page is affected.

## Known limits

- Sounds made with the Web Audio API or the `autoplay` attribute, or in frames without a file of their own (`srcdoc`, `blob:`, `data:`), do not stop when the player leaves the app.
- Before Android 10 a frozen page is not noticed, and its process cannot be stopped. The Back button still works, so offer to leave when it is pressed.
- Closing a frozen page also stops other web views in the app, for example advertisements. They must handle `onRenderProcessGone`, or Android closes the game.
- The font size chosen in the Android settings does not change the page, so its layout is the same on every phone.

## Build

| Task | Command |
| --- | --- |
| Run the unit tests and lint | `./gradlew :plugin:testReleaseUnitTest :plugin:lintRelease` |
| Build the addon and copy it into the demo | `./gradlew :plugin:buildAddon` |
| Prepare the demo, first time only | `godot --headless --path demo --import` |
| Export the demo to `demo/build/` | `godot --headless --path demo --install-android-build-template --export-debug Android` |

`demo/` is the quick start above as a small Godot project. Create the folder `demo/build/` before the first export.

## License

[MIT](LICENSE). The repository also contains the [Gradle wrapper](https://github.com/gradle/gradle) (Apache-2.0), which is only used to build.
