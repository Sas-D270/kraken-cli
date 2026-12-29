using UnityEngine;

namespace Arcadia
{
    [RequireComponent(typeof(Rigidbody))]
    public sealed class VehicleMotor : MonoBehaviour
    {
        [SerializeField] private float acceleration = 18f;
        [SerializeField] private float steering = 75f;
        private Rigidbody body;
        private PlayerMotor driver;
        private Transform vehicleCamera;
        private bool occupied;

        private void Awake() { body = GetComponent<Rigidbody>(); }

        public void Enter(PlayerMotor player, Transform camera)
        {
            driver = player;
            vehicleCamera = camera;
            occupied = true;
            body.velocity = Vector3.zero;
        }

        public void Exit() { occupied = false; driver = null; }

        private void FixedUpdate()
        {
            if (!occupied) return;
            Vector2 input = MobileInput.Move;
            float forward = input.y * acceleration;
            body.AddForce(transform.forward * forward, ForceMode.Acceleration);
            float speedFactor = Mathf.Clamp01(body.velocity.magnitude / 5f);
            float turn = input.x * steering * speedFactor * Time.fixedDeltaTime;
            body.MoveRotation(body.rotation * Quaternion.Euler(0f, turn, 0f));
            body.velocity = Vector3.ClampMagnitude(body.velocity, 24f);
        }

        private void LateUpdate()
        {
            if (!occupied || vehicleCamera == null) return;
            Vector3 target = transform.position + Vector3.up * 2.2f - transform.forward * 6.5f;
            vehicleCamera.position = Vector3.Lerp(vehicleCamera.position, target, 8f * Time.deltaTime);
            vehicleCamera.LookAt(transform.position + Vector3.up);
        }
    }
}
