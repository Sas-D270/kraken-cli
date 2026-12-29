using System.IO;
using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine;
using UnityEngine.SceneManagement;

namespace Arcadia.Editor
{
    [InitializeOnLoad]
    public static class ArcadiaProjectSetup
    {
        private const string ScenePath = "Assets/Scenes/ArcadiaPrototype.unity";

        static ArcadiaProjectSetup()
        {
            EditorApplication.delayCall += EnsureProjectReady;
        }

        [MenuItem("Arcadia/Prepare Android Prototype")]
        public static void EnsureProjectReady()
        {
            if (!Directory.Exists("Assets/Scenes")) Directory.CreateDirectory("Assets/Scenes");
            if (!File.Exists(ScenePath))
            {
                var scene = EditorSceneManager.NewScene(NewSceneSetup.EmptyScene, NewSceneMode.Single);
                EditorSceneManager.SaveScene(scene, ScenePath);
            }

            EditorBuildSettings.scenes = new[]
            {
                new EditorBuildSettingsScene(ScenePath, true)
            };
            PlayerSettings.companyName = "Sas Studio";
            PlayerSettings.productName = "Grand Theft Arcadia";
            PlayerSettings.SetApplicationIdentifier(BuildTargetGroup.Android, "com.sas.arcadia");
            PlayerSettings.defaultInterfaceOrientation = UIOrientation.LandscapeLeft;
            PlayerSettings.allowedAutorotateToLandscapeLeft = true;
            PlayerSettings.allowedAutorotateToLandscapeRight = true;
            PlayerSettings.allowedAutorotateToPortrait = false;
            PlayerSettings.allowedAutorotateToPortraitUpsideDown = false;
        }

        public static void BuildAndroidCi()
        {
            EnsureProjectReady();
            if (!BuildPipeline.IsBuildTargetSupported(BuildTargetGroup.Android, BuildTarget.Android))
                throw new System.Exception("Android Build Support is not installed in this Unity editor.");
            if (!Directory.Exists("Build")) Directory.CreateDirectory("Build");
            var options = new BuildPlayerOptions
            {
                scenes = new[] { ScenePath },
                locationPathName = "Build/GrandTheftArcadia.apk",
                target = BuildTarget.Android,
                options = BuildOptions.None
            };
            var report = BuildPipeline.BuildPlayer(options);
            if (report.summary.result != UnityEditor.Build.Reporting.BuildResult.Succeeded)
                throw new System.Exception("Android APK build failed: " + report.summary.result);
        }

        [MenuItem("Arcadia/Build Android APK")]
        public static void BuildAndroidApk()
        {
            EnsureProjectReady();
            if (!BuildPipeline.IsBuildTargetSupported(BuildTargetGroup.Android, BuildTarget.Android))
            {
                EditorUtility.DisplayDialog("Android module missing",
                    "Install Android Build Support, Android SDK & NDK Tools, and OpenJDK in Unity Hub, then try again.", "OK");
                return;
            }

            string output = EditorUtility.SaveFilePanel("Build Arcadia APK", "", "GrandTheftArcadia.apk", "apk");
            if (string.IsNullOrEmpty(output)) return;
            var options = new BuildPlayerOptions
            {
                scenes = new[] { ScenePath },
                locationPathName = output,
                target = BuildTarget.Android,
                options = BuildOptions.None
            };
            var report = BuildPipeline.BuildPlayer(options);
            EditorUtility.DisplayDialog("Arcadia build",
                report.summary.result + " — " + report.summary.totalSize + " bytes", "OK");
        }
    }
}
