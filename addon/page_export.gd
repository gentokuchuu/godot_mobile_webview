@tool
extends EditorExportPlugin

const PageRules: GDScript = preload("page_rules.gd")
const PAGE_FOLDERS_SETTING: String = "mobile_webview/page_folders"
const ADDONS_FOLDER: String = "res://addons/"
const LIBRARY: String = "bin/mobile_webview.aar"
const HIDDEN_PREFIX: String = "."
const IMPORT_SUFFIX: String = ".import"
const MESSAGE_CATEGORY: String = "WebView"


var _encrypted_files: PackedStringArray = []


static func add_setting() -> void:
	if not ProjectSettings.has_setting(PAGE_FOLDERS_SETTING):
		ProjectSettings.set_setting(PAGE_FOLDERS_SETTING, PackedStringArray())
	ProjectSettings.set_initial_value(PAGE_FOLDERS_SETTING, PackedStringArray())
	ProjectSettings.set_as_basic(PAGE_FOLDERS_SETTING, true)
	ProjectSettings.add_property_info({
		"name": PAGE_FOLDERS_SETTING,
		"type": TYPE_PACKED_STRING_ARRAY,
		"hint": PROPERTY_HINT_TYPE_STRING,
		"hint_string": "%d/%d:" % [TYPE_STRING, PROPERTY_HINT_DIR],
	})


func _get_name() -> String:
	return "MobileWebView"


func _supports_platform(platform: EditorExportPlatform) -> bool:
	return platform is EditorExportPlatformAndroid


func _get_android_libraries(_platform: EditorExportPlatform, _is_debug: bool) -> PackedStringArray:
	var addon_folder: String = (get_script() as Script).resource_path.get_base_dir()
	return PackedStringArray([addon_folder.path_join(LIBRARY).trim_prefix(ADDONS_FOLDER)])


func _export_begin(_features: PackedStringArray, _is_debug: bool, _path: String, _flags: int) -> void:
	if get_export_platform() is not EditorExportPlatformAndroid:
		return
	_encrypted_files.clear()
	_check_file_names()
	for folder: String in ProjectSettings.get_setting(PAGE_FOLDERS_SETTING, PackedStringArray()):
		var problem: String = PageRules.find_folder_problem(folder)
		if problem.is_empty():
			_add_folder(folder)
		else:
			_tell(EditorExportPlatform.EXPORT_MESSAGE_WARNING, problem)
	_check_contents()


func _check_file_names() -> void:
	var preset: EditorExportPreset = get_export_preset()
	if preset.get_encrypt_pck() and preset.get_encrypt_directory():
		_tell(EditorExportPlatform.EXPORT_MESSAGE_ERROR, "No page can be opened, because Encrypt Index hides the file names. Turn it off in the Encryption tab of the preset.")


func _add_folder(folder: String) -> void:
	for file: String in DirAccess.get_files_at(folder):
		if not file.begins_with(HIDDEN_PREFIX) and not file.ends_with(IMPORT_SUFFIX):
			var path: String = folder.path_join(file)
			_note_encryption(path)
			add_file(path, FileAccess.get_file_as_bytes(path), false)
	for child: String in DirAccess.get_directories_at(folder):
		_add_folder(folder.path_join(child))


func _note_encryption(path: String) -> void:
	var preset: EditorExportPreset = get_export_preset()
	if preset.get_encrypt_pck() and PageRules.is_encrypted(path, preset.get_encryption_in_filter(), preset.get_encryption_ex_filter()):
		_encrypted_files.append(path)


func _check_contents() -> void:
	if not _encrypted_files.is_empty():
		_tell(EditorExportPlatform.EXPORT_MESSAGE_ERROR, "Pages cannot use %d encrypted files, for example %s. Exclude the page folders in the Encryption tab of the preset." % [_encrypted_files.size(), _encrypted_files[0]])


func _tell(kind: EditorExportPlatform.ExportMessageType, text: String) -> void:
	get_export_platform().add_message(kind, MESSAGE_CATEGORY, text)
