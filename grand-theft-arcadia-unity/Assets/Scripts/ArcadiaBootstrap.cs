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
        private static Material asphalt;
        private static Material concrete;
        private static Material glass;
        private static Material palmMaterial;
        private static Material lanePaint;
        private static Material carPaint;

        private void Start()
        {
            Application.targetFrameRate = 30;
            Screen.sleepTimeout = SleepTimeout.NeverSleep;
            CreateMaterials();
            BuildLighting();
            BuildDistrictBlockout();
            BuildAtmosphere();
            var car = BuildCar(new Vector3(5f, 0.55f, 3f));
            var player = BuildPlayer(new Vector3(0f, 0.1f, -2f));
            player.GetComponent<PlayerMotor>().SetNearbyVehicle(car);
            MobileInput.Create();
        }

        private static Material MakeMaterial(Color color, float metallic, float smoothness)
        {
            var shader = Shader.Find("Standard");
            var material = new Material(shader);
            material.color = color;
            material.SetFloat("_Metallic", metallic);
            material.SetFloat("_Glossiness", smoothness);
            return material;
        }

        private static void CreateMaterials()
        {
            asphalt = MakeMaterial(new Color(0.075f, 0.085f, 0.10f), 0.05f, 0.28f);
            concrete = MakeMaterial(new Color(0.34f, 0.35f, 0.37f), 0.0f, 0.22f);
            glass = MakeMaterial(new Color(0.10f, 0.19f, 0.25f), 0.45f, 0.82f);
            palmMaterial = MakeMaterial(new Color(0.12f, 0.24f, 0.12f), 0.0f, 0.3f);
            lanePaint = MakeMaterial(new Color(0.85f, 0.78f, 0.57f), 0.0f, 0.35f);
            carPaint = MakeMaterial(new Color(0.62f, 0.075f, 0.035f), 0.72f, 0.78f);
        }

        private static void BuildLighting()
        {
            RenderSettings.ambientMode = UnityEngine.Rendering.AmbientMode.Trilight;
            RenderSettings.ambientSkyColor = new Color(0.34f, 0.40f, 0.52f);
            RenderSettings.ambientEquatorColor = new Color(0.42f, 0.34f, 0.29f);
            RenderSettings.ambientGroundColor = new Color(0.16f, 0.13f, 0.12f);
            RenderSettings.ambientIntensity = 1f;
            RenderSettings.fog = true;
            RenderSettings.fogMode = FogMode.ExponentialSquared;
            RenderSettings.fogColor = new Color(0.72f, 0.48f, 0.34f);
            RenderSettings.fogDensity = 0.006f;

            var sun = new GameObject("Arcadia Golden Hour Sun").AddComponent<Light>();
            sun.type = LightType.Directional;
            sun.color = new Color(1f, 0.72f, 0.48f);
            sun.intensity = 1.25f;
            sun.shadows = LightShadows.Soft;
            sun.transform.rotation = Quaternion.Euler(12f, -32f, 0f);
        }

        private static void BuildDistrictBlockout()
        {
            MakeBox("Ground", new Vector3(0f, -0.35f, 0f), new Vector3(90f, 0.5f, 90f), concrete);
            MakeBox("Main road", new Vector3(0f, -0.05f, 0f), new Vector3(12f, 0.12f, 90f), asphalt);
            MakeBox("Cross road", new Vector3(0f, -0.04f, 0f), new Vector3(90f, 0.13f, 10f), asphalt);

            for (int z = -40; z <= 40; z += 8)
            {
                MakeBox("Lane dash", new Vector3(0f, 0.025f, z), new Vector3(0.13f, 0.025f, 3.2f), lanePaint);
                BuildPalm(new Vector3(-8.8f, 0f, z));
                BuildPalm(new Vector3(8.8f, 0f, z));
            }

            for (int i = 0; i < 12; i++)
            {
                float x = (i % 2 == 0 ? -1f : 1f) * (14f + (i % 3) * 5f);
                float z = -38f + i * 7f;
                float height = 8f + (i % 4) * 3.5f;
                var building = MakeBox("District building " + i,
                    new Vector3(x, height * 0.5f, z), new Vector3(8f, height, 7f),
                    i % 2 == 0 ? concrete : glass);
                building.isStatic = true;
            }

            var probeObject = new GameObject("Street Reflection Probe");
            var probe = probeObject.AddComponent<ReflectionProbe>();
            probe.size = new Vector3(34f, 14f, 70f);
            probe.resolution = 64;
            probe.refreshMode = ReflectionProbeRefreshMode.ViaScripting;
            probe.timeSlicingMode = ReflectionProbeTimeSlicingMode.IndividualFaces;
        }

        private static void BuildPalm(Vector3 position)
        {
            var trunk = GameObject.CreatePrimitive(PrimitiveType.Cylinder);
            trunk.name = "Palm trunk";
            trunk.transform.position = position + Vector3.up * 2.1f;
            trunk.transform.localScale = new Vector3(0.22f, 2.1f, 0.22f);
            trunk.GetComponent<Renderer>().sharedMaterial = concrete;

            for (int i = 0; i < 5; i++)
            {
                var leaf = GameObject.CreatePrimitive(PrimitiveType.Capsule);
                leaf.name = "Palm frond";
                leaf.transform.position = position + Vector3.up * 4.2f;
                leaf.transform.rotation = Quaternion.Euler(0f, i * 72f, 48f);
                leaf.transform.localScale = new Vector3(0.12f, 1.8f, 0.34f);
                leaf.GetComponent<Renderer>().sharedMaterial = palmMaterial;
            }
        }

        private static void BuildAtmosphere()
        {
            var dust = new GameObject("Golden Hour Dust").AddComponent<ParticleSystem>();
            var main = dust.main;
            main.loop = true;
            main.startLifetime = 8f;
            main.startSpeed = 0.12f;
            main.startSize = 0.035f;
            main.maxParticles = 90;
            main.startColor = new Color(1f, 0.72f, 0.45f, 0.22f);
            var emission = dust.emission;
            emission.rateOverTime = 8f;
            var shape = dust.shape;
            shape.shapeType = ParticleSystemShapeType.Box;
            shape.scale = new Vector3(34f, 5f, 70f);
            dust.transform.position = new Vector3(0f, 2.5f, 0f);
            var renderer = dust.GetComponent<ParticleSystemRenderer>();
            renderer.renderMode = ParticleSystemRenderMode.Billboard;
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
            body.GetComponent<Renderer>().sharedMaterial = carPaint;
            var rb = root.AddComponent<Rigidbody>();
            rb.mass = 1200f;
            rb.interpolation = RigidbodyInterpolation.Interpolate;
            rb.constraints = RigidbodyConstraints.FreezeRotationX | RigidbodyConstraints.FreezeRotationZ;
            return root.AddComponent<VehicleMotor>();
        }

        private static GameObject MakeBox(string name, Vector3 position, Vector3 scale, Material material)
        {
            var box = GameObject.CreatePrimitive(PrimitiveType.Cube);
            box.name = name;
            box.transform.position = position;
            box.transform.localScale = scale;
            box.GetComponent<Renderer>().sharedMaterial = material;
            return box;
        }
    }
}
