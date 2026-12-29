using UnityEngine;

namespace Arcadia
{
    public static class ArcadiaBootstrap
    {
        [RuntimeInitializeOnLoadMethod(RuntimeInitializeLoadType.AfterSceneLoad)]
        private static void StartPrototype()
        {
            if (Object.FindObjectOfType<ArcadiaWorld>() != null) return;
            new GameObject("Arcadia Runtime").AddComponent<ArcadiaWorld>();
        }
    }

    public sealed class ArcadiaWorld : MonoBehaviour
    {
        private void Start()
        {
            Application.targetFrameRate = 30;
            Screen.sleepTimeout = SleepTimeout.NeverSleep;
            BuildLighting();
            BuildDistrictBlockout();
            var car = BuildCar(new Vector3(5f, 0.55f, 3f));
            var player = BuildPlayer(new Vector3(0f, 0.1f, -2f));
            player.GetComponent<PlayerMotor>().SetNearbyVehicle(car);
            MobileInput.Create();
        }

        private static void BuildLighting()
        {
            RenderSettings.ambientLight = new Color(0.48f, 0.48f, 0.5f);
            var sun = new GameObject("Arcadia Sun").AddComponent<Light>();
            sun.type = LightType.Directional;
            sun.intensity = 1.1f;
            sun.transform.rotation = Quaternion.Euler(48f, -32f, 0f);
        }

        private static void BuildDistrictBlockout()
        {
            MakeBox("Ground", new Vector3(0f, -0.35f, 0f), new Vector3(90f, 0.5f, 90f), new Color(0.22f, 0.24f, 0.25f));
            MakeBox("Main road", new Vector3(0f, -0.05f, 0f), new Vector3(12f, 0.12f, 90f), new Color(0.11f, 0.12f, 0.13f));
            MakeBox("Cross road", new Vector3(0f, -0.04f, 0f), new Vector3(90f, 0.13f, 10f), new Color(0.12f, 0.13f, 0.14f));
            for (int i = 0; i < 8; i++)
            {
                float x = (i % 2 == 0 ? -1f : 1f) * (13f + (i % 3) * 5f);
                float z = -28f + i * 8f;
                float height = 7f + (i % 4) * 3.5f;
                MakeBox("District building " + i, new Vector3(x, height * 0.5f, z), new Vector3(8f, height, 7f), new Color(0.28f + (i % 2) * 0.05f, 0.29f, 0.31f));
            }
        }

        private static GameObject BuildPlayer(Vector3 position)
        {
            var root = new GameObject("Dami - Player");
            root.transform.position = position;
            var controller = root.AddComponent<CharacterController>();
            controller.height = 1.8f;
            controller.radius = 0.35f;
            controller.center = new Vector3(0f, 0.9f, 0f);
            var body = GameObject.CreatePrimitive(PrimitiveType.Capsule);
            body.name = "Temporary character visual";
            body.transform.SetParent(root.transform, false);
            body.transform.localPosition = new Vector3(0f, 0.9f, 0f);
            body.transform.localScale = new Vector3(0.7f, 0.9f, 0.7f);
            Object.Destroy(body.GetComponent<Collider>());
            var motor = root.AddComponent<PlayerMotor>();
            var cameraObject = new GameObject("Third Person Camera");
            var camera = cameraObject.AddComponent<Camera>();
            camera.tag = "MainCamera";
            cameraObject.AddComponent<AudioListener>();
            motor.SetCamera(camera.transform);
            return root;
        }

        private static VehicleMotor BuildCar(Vector3 position)
        {
            var root = new GameObject("Arcadia Compact - Vehicle");
            root.transform.position = position;
            var body = GameObject.CreatePrimitive(PrimitiveType.Cube);
            body.name = "Temporary vehicle body";
            body.transform.SetParent(root.transform, false);
            body.transform.localPosition = new Vector3(0f, 0.55f, 0f);
            body.transform.localScale = new Vector3(2f, 0.8f, 3.8f);
            body.GetComponent<Renderer>().material.color = new Color(0.55f, 0.08f, 0.06f);
            var rb = root.AddComponent<Rigidbody>();
            rb.mass = 1200f;
            rb.interpolation = RigidbodyInterpolation.Interpolate;
            rb.constraints = RigidbodyConstraints.FreezeRotationX | RigidbodyConstraints.FreezeRotationZ;
            var motor = root.AddComponent<VehicleMotor>();
            return motor;
        }

        private static GameObject MakeBox(string name, Vector3 position, Vector3 scale, Color color)
        {
            var box = GameObject.CreatePrimitive(PrimitiveType.Cube);
            box.name = name;
            box.transform.position = position;
            box.transform.localScale = scale;
            box.GetComponent<Renderer>().material.color = color;
            return box;
        }
    }
}
