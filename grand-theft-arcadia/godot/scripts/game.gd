extends Node3D

const PLAYER_SCRIPT = preload("res://scripts/player.gd")
const CAR_SCRIPT = preload("res://scripts/vehicle.gd")

var player: CharacterBody3D
var car: CharacterBody3D
var active_vehicle := false
var mission_stage := 0
var hud: Label
var prompt: Label
var mission_label: Label
var finish_marker: MeshInstance3D
var collectibles: Array[Node3D] = []

func _ready() -> void:
	_build_environment()
	_build_player()
	_build_vehicle()
	_build_mission()
	_build_hud()
	Input.mouse_mode = Input.MOUSE_MODE_CAPTURED

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventKey and event.pressed and event.keycode == KEY_ESCAPE:
		Input.mouse_mode = Input.MOUSE_MODE_VISIBLE
	if event is InputEventMouseButton and event.pressed:
		Input.mouse_mode = Input.MOUSE_MODE_CAPTURED
	if event.is_action_pressed("interact"):
		_interact()

func _physics_process(_delta: float) -> void:
	if not is_instance_valid(player):
		return
	var target := car.global_position if active_vehicle else player.global_position
	if not active_vehicle and is_instance_valid(car):
		var distance := player.global_position.distance_to(car.global_position)
		prompt.text = "E  ENTER VEHICLE" if distance < 4.0 else "EXPLORE  •  FIND THE SIGNALS"
		if distance < 4.0 and Input.is_action_just_pressed("interact"):
			_enter_vehicle()
	if active_vehicle and is_instance_valid(car):
		prompt.text = "E  EXIT VEHICLE"
		if car.global_position.distance_to(Vector3(0, 0, -38)) < 5.0 and mission_stage >= 3:
			mission_stage = 4
	_check_collectibles()
	_update_hud()

func _build_environment() -> void:
	var world_env := WorldEnvironment.new()
	var env := Environment.new()
	env.background_mode = Environment.BG_COLOR
	env.background_color = Color(0.20, 0.31, 0.39)
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color(0.72, 0.79, 0.88)
	env.ambient_light_energy = 0.65
	env.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	world_env.environment = env
	add_child(world_env)

	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-48, -28, 0)
	sun.light_energy = 1.15
	sun.shadow_enabled = true
	add_child(sun)

	_box("Ground", Vector3(0, -0.6, -12), Vector3(150, 1, 150), Color(0.16, 0.22, 0.20), true)
	_box("Main avenue", Vector3(0, -0.08, -12), Vector3(13, 0.12, 130), Color(0.075, 0.085, 0.095), true)
	for z in range(-65, 55, 12):
		_box("Lane marking", Vector3(0, 0.0, z), Vector3(0.18, 0.025, 4.5), Color(0.88, 0.77, 0.48), false)
	for side in [-1, 1]:
		for i in range(7):
			var z := -58.0 + i * 17.0
			var h := 8.0 + float((i * 7 + side * 3) % 5) * 2.8
			var width := 8.0 + float(i % 3) * 2.0
			var pos := Vector3(side * (13.0 + width * 0.5), h * 0.5, z)
			var color := [Color(0.23, 0.29, 0.33), Color(0.31, 0.30, 0.27), Color(0.19, 0.26, 0.29)][i % 3]
			_box("District building", pos, Vector3(width, h, 10.5), color, true)
			_box("Roof detail", pos + Vector3(0, h * 0.5 + 0.25, 0), Vector3(width * 0.92, 0.5, 9.8), Color(0.11, 0.15, 0.18), false)
	for i in range(12):
		var z := -56.0 + i * 10.0
		_box("Street light pole", Vector3(8.2, 3.0, z), Vector3(0.13, 6.0, 0.13), Color(0.12, 0.14, 0.15), false)
		_box("Street light arm", Vector3(7.5, 5.8, z), Vector3(1.5, 0.12, 0.12), Color(0.12, 0.14, 0.15), false)

func _build_player() -> void:
	player = CharacterBody3D.new()
	player.name = "Player"
	player.set_script(PLAYER_SCRIPT)
	player.position = Vector3(-3, 0.15, 12)
	add_child(player)

func _build_vehicle() -> void:
	car = CharacterBody3D.new()
	car.name = "Vehicle"
	car.set_script(CAR_SCRIPT)
	car.position = Vector3(4, 0.2, 5)
	add_child(car)

func _build_mission() -> void:
	for i in range(3):
		var marker := _make_marker(Color(0.15, 0.85, 0.95))
		marker.position = Vector3(-3 + i * 3, 1.2, -8.0 - i * 10.0)
		add_child(marker)
		collectibles.append(marker)
	finish_marker = _make_marker(Color(1.0, 0.68, 0.18))
	finish_marker.position = Vector3(0, 1.4, -38)
	add_child(finish_marker)

func _build_hud() -> void:
	var layer := CanvasLayer.new()
	add_child(layer)
	var panel := PanelContainer.new()
	panel.position = Vector2(22, 20)
	panel.custom_minimum_size = Vector2(410, 100)
	layer.add_child(panel)
	var column := VBoxContainer.new()
	panel.add_child(column)
	hud = Label.new()
	hud.add_theme_font_size_override("font_size", 19)
	hud.text = "ARCADIA  •  EAST DISTRICT"
	column.add_child(hud)
	mission_label = Label.new()
	mission_label.add_theme_font_size_override("font_size", 15)
	column.add_child(mission_label)
	prompt = Label.new()
	prompt.anchor_left = 0.5
	prompt.anchor_top = 1.0
	prompt.anchor_right = 0.5
	prompt.anchor_bottom = 1.0
	prompt.offset_left = -190
	prompt.offset_top = -85
	prompt.offset_right = 190
	prompt.offset_bottom = -40
	prompt.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	prompt.add_theme_font_size_override("font_size", 22)
	layer.add_child(prompt)
	var help := Label.new()
	help.text = "WASD MOVE  •  SHIFT SPRINT  •  SPACE JUMP/BRAKE  •  E INTERACT"
	help.anchor_top = 1.0
	help.anchor_bottom = 1.0
	help.offset_top = -28
	help.offset_right = 1000
	help.add_theme_font_size_override("font_size", 13)
	layer.add_child(help)

func _enter_vehicle() -> void:
	if active_vehicle:
		return
	active_vehicle = true
	player.visible = false
	player.set_physics_process(false)
	player.camera.current = false
	car.camera.current = true
	car.set_physics_process(true)
	car.global_position = player.global_position + Vector3(0.8, 0, 0)
	car.rotation.y = player.rotation.y

func _exit_vehicle() -> void:
	if not active_vehicle:
		return
	active_vehicle = false
	player.global_position = car.global_position + car.global_transform.basis.x * 2.0 + Vector3.UP * 0.2
	player.rotation.y = car.rotation.y
	player.visible = true
	player.set_physics_process(true)
	player.camera.current = true
	car.camera.current = false
	car.set_physics_process(false)
	car.velocity = Vector3.ZERO

func _interact() -> void:
	if active_vehicle:
		_exit_vehicle()
	elif player.global_position.distance_to(car.global_position) < 4.0:
		_enter_vehicle()

func _check_collectibles() -> void:
	if active_vehicle:
		return
	for marker in collectibles:
		if is_instance_valid(marker) and player.global_position.distance_to(marker.global_position) < 2.0:
			marker.queue_free()
			mission_stage += 1
	if mission_stage >= 3 and is_instance_valid(finish_marker):
		finish_marker.visible = true

func _update_hud() -> void:
	var remaining := 3 - mini(mission_stage, 3)
	hud.text = "ARCADIA  •  EAST DISTRICT     %s" % ("DRIVING" if active_vehicle else "ON FOOT")
	if mission_stage < 3:
		mission_label.text = "FIRST CONTACT  •  Find the 3 signal beacons (%d left)" % remaining
	elif mission_stage == 3:
		mission_label.text = "SIGNAL FOUND  •  Enter the car and reach the amber marker"
	else:
		mission_label.text = "MISSION COMPLETE  •  First Contact"

func _make_marker(color: Color) -> MeshInstance3D:
	var marker := MeshInstance3D.new()
	var mesh := CylinderMesh.new()
	mesh.top_radius = 0.08
	mesh.bottom_radius = 0.65
	mesh.height = 2.0
	marker.mesh = mesh
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.emission_enabled = true
	material.emission = color
	material.emission_energy_multiplier = 1.8
	marker.material_override = material
	return marker

func _box(label: String, pos: Vector3, size: Vector3, color: Color, collision: bool) -> void:
	var body := StaticBody3D.new() if collision else Node3D.new()
	body.name = label
	body.position = pos
	var mesh_instance := MeshInstance3D.new()
	var mesh := BoxMesh.new()
	mesh.size = size
	mesh_instance.mesh = mesh
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.roughness = 0.82
	mesh_instance.material_override = material
	body.add_child(mesh_instance)
	if collision:
		var shape := CollisionShape3D.new()
		var box_shape := BoxShape3D.new()
		box_shape.size = size
		shape.shape = box_shape
		body.add_child(shape)
	add_child(body)
