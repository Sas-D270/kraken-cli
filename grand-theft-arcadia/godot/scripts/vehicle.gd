extends CharacterBody3D

@export var acceleration := 13.0
@export var brake_force := 24.0
@export var max_speed := 22.0
@export var reverse_speed := 7.0
@export var steering_rate := 1.65
var gravity := 18.0
var speed := 0.0
var camera: Camera3D

func _ready() -> void:
	set_physics_process(false)
	var root := Node3D.new()
	add_child(root)
	_add_box(root, Vector3(0, 0.65, 0), Vector3(2.0, 0.65, 3.8), Color(0.78, 0.43, 0.12))
	_add_box(root, Vector3(0, 1.15, -0.25), Vector3(1.45, 0.55, 1.75), Color(0.08, 0.16, 0.2))
	for x in [-0.88, 0.88]:
		for z in [-1.15, 1.15]:
			_add_box(root, Vector3(x, 0.35, z), Vector3(0.28, 0.58, 0.62), Color(0.025, 0.03, 0.035))
	var shape := CollisionShape3D.new()
	var box := BoxShape3D.new()
	box.size = Vector3(2.0, 1.2, 3.8)
	shape.shape = box
	shape.position.y = 0.65
	add_child(shape)
	camera = Camera3D.new()
	camera.position = Vector3(0, 4.1, 8.5)
	camera.rotation_degrees = Vector3(-14, 0, 0)
	camera.fov = 76
	add_child(camera)

func _physics_process(delta: float) -> void:
	var throttle := Input.get_action_strength("move_forward") - Input.get_action_strength("move_back")
	var steering := Input.get_action_strength("move_right") - Input.get_action_strength("move_left")
	if throttle > 0:
		speed = move_toward(speed, max_speed, acceleration * delta)
	elif throttle < 0:
		speed = move_toward(speed, -reverse_speed, brake_force * delta)
	else:
		speed = move_toward(speed, 0, 5.5 * delta)
	if Input.is_action_pressed("vehicle_brake"):
		speed = move_toward(speed, 0, brake_force * delta)
	var steering_factor := clampf(abs(speed) / 7.0, 0.15, 1.0)
	rotation.y -= steering * steering_rate * steering_factor * delta * signf(speed if abs(speed) > 0.1 else 1.0)
	velocity.y -= gravity * delta
	var forward := -global_transform.basis.z
	velocity.x = forward.x * speed
	velocity.z = forward.z * speed
	move_and_slide()
	camera.global_position = camera.global_position.lerp(global_position + global_transform.basis * Vector3(0, 4.1, 8.5), 5.0 * delta)
	camera.look_at(global_position + forward * 2.0 + Vector3.UP, Vector3.UP)

func _add_box(parent: Node3D, pos: Vector3, size: Vector3, color: Color) -> void:
	var mesh_instance := MeshInstance3D.new()
	var mesh := BoxMesh.new()
	mesh.size = size
	mesh_instance.mesh = mesh
	mesh_instance.position = pos
	var material := StandardMaterial3D.new()
	material.albedo_color = color
	material.metallic = 0.25
	material.roughness = 0.38
	mesh_instance.material_override = material
	parent.add_child(mesh_instance)
