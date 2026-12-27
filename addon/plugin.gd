@tool
extends EditorPlugin

const PageExport: GDScript = preload("page_export.gd")

var _page_export: EditorExportPlugin


func _enter_tree() -> void:
	PageExport.add_setting()
	_page_export = PageExport.new()
	add_export_plugin(_page_export)


func _exit_tree() -> void:
	remove_export_plugin(_page_export)
	_page_export = null
