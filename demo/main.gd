extends CenterContainer

const PLUGIN: StringName = &"MobileWebView"
const PAGE: String = "res://page/index.html"

var _web_view: Object

@onready var _button: Button = $Button


func _ready() -> void:
	if not Engine.has_singleton(PLUGIN):
		_button.text = "Run this on an Android device"
		_button.disabled = true
		return
	_web_view = Engine.get_singleton(PLUGIN)
	_web_view.connect("ipc_message", _on_message)
	_web_view.connect("page_failed", func(reason: String) -> void: _button.text = reason)
	_web_view.connect("back_pressed", func() -> void: _web_view.call("close"))
	_button.pressed.connect(func() -> void: _web_view.call("open", PAGE))


func _on_message(text: String) -> void:
	var message: Dictionary = JSON.parse_string(text)
	match message["type"]:
		"hello":
			_web_view.call("postMessage", "Hello from Godot!")
		"close":
			_web_view.call("close")
