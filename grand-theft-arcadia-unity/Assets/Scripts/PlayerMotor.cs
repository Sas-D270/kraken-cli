using UnityEngine;

namespace Arcadia
{
    [RequireComponent(typeof(CharacterController))]
    public sealed class PlayerMotor : MonoBehaviour
    {
        [SerializeField] private float walkSpeed = 4.2f;
        [SerializeField] private float sprintSpeed = 6.5f;
        [SerializeField] private float jumpHeight = 1.15f;
        [SerializeField] private float gravity = -22f;
        private CharacterController controller;
        private Transform cameraTransform;
        private VehicleMotor nearbyVehicle;
        private VehicleMotor currentVehicle;
        private Vector3 verticalVelocity;
        private float yaw;
        private float pitch = 15f;

        private void Awake() { controller = GetComponent<CharacterController>(); }

        public void SetCamera(Transform camera) { cameraTransform = camera; UpdateCamera(); }
        public void SetNearbyVehicle(VehicleMotor vehicle) { nearbyVehicle = vehicle; }

        private void Update()
        {
            if (currentVehicle != null)
            {
                if (MobileInput.InteractPressed) ExitVehicle();
                return;
            }

            yaw += MobileInput.LookDelta.x * 0.12f;
            pitch = Mathf.Clamp(pitch - MobileInput.LookDelta.y * 0.10f, -8f, 55f);
            UpdateCamera();

            Vector2 move = MobileInput.Move;
            Vector3 forward = Quaternion.Euler(0f, yaw, 0f) * Vector3.forward;
            Vector3 right = Quaternion.Euler(0f, yaw, 0f) * Vector3.right;
            Vector3 direction = Vector3.ClampMagnitude(forward * move.y + right * move.x, 1f);
            float speed = MobileInput.SprintHeld ? sprintSpeed : walkSpeed;
            controller.Move(direction * speed * Time.deltaTime);

            if (controller.isGrounded && verticalVelocity.y < 0f) verticalVelocity.y = -2f;
            if (controller.isGrounded && MobileInput.JumpPressed) verticalVelocity.y = Mathf.Sqrt(jumpHeight * -2f * gravity);
            verticalVelocity.y += gravity * Time.deltaTime;
            controller.Move(verticalVelocity * Time.deltaTime);

            if (direction.sqrMagnitude > 0.02f)
                transform.rotation = Quaternion.Slerp(transform.rotation, Quaternion.LookRotation(direction), 12f * Time.deltaTime);

            if (MobileInput.InteractPressed && nearbyVehicle != null)
                EnterVehicle();
        }

        private void UpdateCamera()
        {
            if (cameraTransform == null) return;
            Quaternion rotation = Quaternion.Euler(pitch, yaw, 0f);
            Vector3 target = transform.position + Vector3.up * 1.45f;
            cameraTransform.position = target - rotation * Vector3.forward * 5.5f;
            cameraTransform.rotation = rotation;
        }

        private void EnterVehicle()
        {
            if (nearbyVehicle == null) return;
            currentVehicle = nearbyVehicle;
            controller.enabled = false;
            nearbyVehicle.Enter(this, cameraTransform);
        }

        private void ExitVehicle()
        {
            if (currentVehicle == null) return;
            var vehicle = currentVehicle;
            currentVehicle = null;
            transform.position = vehicle.transform.position + vehicle.transform.right * 2f + Vector3.up * 0.2f;
            controller.enabled = true;
            vehicle.Exit();
            UpdateCamera();
        }
    }
}
