using UnityEngine;
using UnityEngine.EventSystems;
using UnityEngine.UI;

namespace Arcadia
{
    public sealed class MobileInput : MonoBehaviour
    {
        public static Vector2 Move { get; private set; }
        public static Vector2 LookDelta { get; private set; }
        public static bool SprintHeld { get; private set; }
        public static bool JumpPressed { get; private set; }
        public static bool InteractPressed { get; private set; }
        private static MobileInput instance;
        private RectTransform stick;
        private Vector2 stickOrigin;
        private int stickFinger = -1;
        private int lookFinger = -1;
        private Vector2 lastLook;

        public static void Create()
        {
            if (instance != null) return;
            var go = new GameObject("Mobile Touch Controls");
            instance = go.AddComponent<MobileInput>();
            instance.BuildUI();
        }

        private void Update()
        {
            LookDelta = Vector2.zero;
            JumpPressed = false;
            InteractPressed = false;
            if (Input.touchCount == 0)
            {
                Move = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));
                SprintHeld = Input.GetKey(KeyCode.LeftShift);
                if (Input.GetKeyDown(KeyCode.Space)) JumpPressed = true;
                if (Input.GetKeyDown(KeyCode.E)) InteractPressed = true;
                if (Input.GetMouseButton(1)) LookDelta = new Vector2(Input.GetAxis("Mouse X") * 8f, Input.GetAxis("Mouse Y") * 8f);
                return;
            }

            for (int i = 0; i < Input.touchCount; i++)
            {
                Touch t = Input.GetTouch(i);
                if (t.phase == TouchPhase.Began)
                {
                    if (t.position.x < Screen.width * 0.42f && stickFinger == -1)
                    {
                        stickFinger = t.fingerId;
                        stickOrigin = t.position;
                    }
                    else if (t.position.x >= Screen.width * 0.42f && lookFinger == -1)
                    {
                        lookFinger = t.fingerId;
                        lastLook = t.position;
                    }
                }
                if (t.fingerId == stickFinger)
                {
                    Vector2 delta = Vector2.ClampMagnitude((t.position - stickOrigin) / 90f, 1f);
                    Move = delta;
                    if (t.phase == TouchPhase.Ended || t.phase == TouchPhase.Canceled) { stickFinger = -1; Move = Vector2.zero; }
                }
                if (t.fingerId == lookFinger)
                {
                    if (t.phase == TouchPhase.Moved) LookDelta = t.position - lastLook;
                    lastLook = t.position;
                    if (t.phase == TouchPhase.Ended || t.phase == TouchPhase.Canceled) lookFinger = -1;
                }
            }
        }

        private void BuildUI()
        {
            var canvasGo = new GameObject("Touch HUD", typeof(Canvas), typeof(CanvasScaler), typeof(GraphicRaycaster));
            var canvas = canvasGo.GetComponent<Canvas>();
            canvas.renderMode = RenderMode.ScreenSpaceOverlay;
            var scaler = canvasGo.GetComponent<CanvasScaler>();
            scaler.uiScaleMode = CanvasScaler.ScaleMode.ScaleWithScreenSize;
            scaler.referenceResolution = new Vector2(1600, 900);
            var eventGo = new GameObject("EventSystem", typeof(EventSystem), typeof(StandaloneInputModule));

            MakeButton(canvas.transform, "JUMP", new Vector2(0.90f, 0.24f), () => JumpPressed = true);
            MakeButton(canvas.transform, "SPRINT", new Vector2(0.82f, 0.13f), () => SprintHeld = true);
            MakeButton(canvas.transform, "ENTER / EXIT", new Vector2(0.90f, 0.10f), () => InteractPressed = true);
            var hint = new GameObject("Control hint", typeof(RectTransform), typeof(Text));
            hint.transform.SetParent(canvas.transform, false);
            var rt = hint.GetComponent<RectTransform>();
            rt.anchorMin = new Vector2(0.5f, 0.94f); rt.anchorMax = new Vector2(0.5f, 0.94f);
            rt.sizeDelta = new Vector2(500f, 42f);
            var text = hint.GetComponent<Text>();
            text.text = "ARCADIA  |  TOUCH LEFT TO MOVE  •  DRAG RIGHT TO LOOK";
            text.alignment = TextAnchor.MiddleCenter;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.color = Color.white;
            text.fontSize = 18;
        }

        private void MakeButton(Transform parent, string label, Vector2 anchor, System.Action action)
        {
            var go = new GameObject(label, typeof(RectTransform), typeof(Image), typeof(Button));
            go.transform.SetParent(parent, false);
            var rt = go.GetComponent<RectTransform>();
            rt.anchorMin = anchor; rt.anchorMax = anchor; rt.sizeDelta = new Vector2(150f, 68f);
            var image = go.GetComponent<Image>();
            image.color = new Color(0.05f, 0.07f, 0.09f, 0.72f);
            var button = go.GetComponent<Button>();
            button.onClick.AddListener(() => action());
            var textGo = new GameObject("Label", typeof(RectTransform), typeof(Text));
            textGo.transform.SetParent(go.transform, false);
            var labelRt = textGo.GetComponent<RectTransform>();
            labelRt.anchorMin = Vector2.zero; labelRt.anchorMax = Vector2.one; labelRt.offsetMin = Vector2.zero; labelRt.offsetMax = Vector2.zero;
            var text = textGo.GetComponent<Text>();
            text.text = label; text.alignment = TextAnchor.MiddleCenter;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.color = Color.white; text.fontSize = 20;
        }
    }
}
