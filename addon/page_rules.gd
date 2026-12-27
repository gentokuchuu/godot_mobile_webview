extends RefCounted

const PROJECT: String = "res://"
const PARENT: String = "res://.."


static func find_folder_problem(folder: String) -> String:
	var path: String = folder.simplify_path()
	if not path.begins_with(PROJECT) or path == PROJECT or path.begins_with(PARENT):
		return "Page Folders has the entry \"%s\", which is skipped. Choose a folder inside the project." % folder
	if not DirAccess.dir_exists_absolute(path):
		return "The page folder %s is missing, so the game cannot open it." % folder
	return ""


static func is_encrypted(path: String, included: String, excluded: String) -> bool:
	return _matches(path, included) and not _matches(path, excluded)


static func _matches(path: String, filters: String) -> bool:
	for part: String in filters.split(",", false):
		var filter: String = part.strip_edges()
		if path.matchn(filter) or path.trim_prefix(PROJECT).matchn(filter):
			return true
	return false
