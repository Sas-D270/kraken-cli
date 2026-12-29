using System.Collections.Generic;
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
        private static bool jumpPressed;
        private static bool interactPressed;
        private static MobileInput instance;
        private int stickFinger = -1;
        private int lookFinger = -1;
        private Vector2 stickOrigin;
        private Vector2 lastLook;

        public static bool ConsumeJump() { bool value = jumpPressed; jumpPressed = false; return value; }
        public static bool ConsumeInteract() { bool value = interactPressed; interactPressed = false; return value; }
        public static void SetSprint(bool value) { SprintHeld = value; }
        public static void PressJump() { jumpPressed = true; }
        public static void PressInteract() { interactPressed = true; }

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
            if (Input.touchCount == 0)
            {
                Move = new Vector2(Input.GetAxisRaw("Horizontal"), Input.GetAxisRaw("Vertical"));
                SprintHeld = Input.GetKey(KeyCode.LeftShift);
                if (Input.GetKeyDown(KeyCode.Space)) PressJump();
                if (Input.GetKeyDown(KeyCode.E)) PressInteract();
                if (Input.GetMouseButton(1))
                    LookDelta = new Vector2(Input.GetAxis("Mouse X") * 8f, Input.GetAxis("Mouse Y") * 8f);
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
                    Move = Vector2.ClampMagnitude((t.position - stickOrigin) / 90f, 1f);
                    if (t.phase == TouchPhase.Ended || t.phase == TouchPhase.Canceled)
                    {
                        stickFinger = -1;
                        Move = Vector2.zero;
                    }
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
            scaler.referenceResolution = new Vector2(1600f, 900f);
            new GameObject("EventSystem", typeof(EventSystem), typeof(StandaloneInputModule));

            MakeJoystickGuide(canvas.transform);
            MakeButton(canvas.transform, "JUMP", new Vector2(0.90f, 0.27f), PressJump, null);
            MakeButton(canvas.transform, "SPRINT", new Vector2(0.80f, 0.14f), null, SetSprint);
            MakeButton(canvas.transform, "ENTER / EXIT", new Vector2(0.91f, 0.10f), PressInteract, null);

            var hint = new GameObject("Control hint", typeof(RectTransform), typeof(Text));
            hint.transform.SetParent(canvas.transform, false);
            var rt = hint.GetComponent<RectTransform>();
            rt.anchorMin = new Vector2(0.5f, 0.94f);
            rt.anchorMax = new Vector2(0.5f, 0.94f);
            rt.sizeDelta = new Vector2(600f, 42f);
            var text = hint.GetComponent<Text>();
            text.text = "ARCADIA  |  LEFT: MOVE     RIGHT: LOOK";
            text.alignment = TextAnchor.MiddleCenter;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.color = Color.white;
            text.fontSize = 18;
        }

        private void MakeJoystickGuide(Transform parent)
        {
            var ring = new GameObject("Joystick guide", typeof(RectTransform), typeof(Image));
            ring.transform.SetParent(parent, false);
            var rt = ring.GetComponent<RectTransform>();
            rt.anchorMin = new Vector2(0.14f, 0.18f);
            rt.anchorMax = new Vector2(0.14f, 0.18f);
            rt.sizeDelta = new Vector2(190f, 190f);
            ring.GetComponent<Image>().color = new Color(1f, 1f, 1f, 0.10f);
        }

        private void MakeButton(Transform parent, string label, Vector2 anchor, System.Action click, System.Action<bool> hold)
        {
            var go = new GameObject(label, typeof(RectTransform), typeof(Image), typeof(Button), typeof(EventTrigger));
            go.transform.SetParent(parent, false);
            var rt = go.GetComponent<RectTransform>();
            rt.anchorMin = anchor;
            rt.anchorMax = anchor;
            rt.sizeDelta = new Vector2(160f, 70f);
            go.GetComponent<Image>().color = new Color(0.05f, 0.07f, 0.09f, 0.72f);
            go.GetComponent<Button>().onClick.AddListener(() => { if (click != null) click(); });

            var trigger = go.GetComponent<EventTrigger>();
            if (hold != null)
            {
                AddEvent(trigger, EventTriggerType.PointerDown, _ => hold(true));
                AddEvent(trigger, EventTriggerType.PointerUp, _ => hold(false));
                AddEvent(trigger, EventTriggerType.PointerExit, _ => hold(false));
            }

            var labelGo = new GameObject("Label", typeof(RectTransform), typeof(Text));
            labelGo.transform.SetParent(go.transform, false);
            var labelRt = labelGo.GetComponent<RectTransform>();
            labelRt.anchorMin = Vector2.zero;
            labelRt.anchorMax = Vector2.one;
            labelRt.offsetMin = Vector2.zero;
            labelRt.offsetMax = Vector2.zero;
            var text = labelGo.GetComponent<Text>();
            text.text = label;
            text.alignment = TextAnchor.MiddleCenter;
            text.font = Resources.GetBuiltinResource<Font>("Arial.ttf");
            text.color = Color.white;
            text.fontSize = 19;
        }

        private static void AddEvent(EventTrigger trigger, EventTriggerType type, System.Action<BaseEventData> callback)
        {
            var entry = new EventTrigger.Entry { eventID = type };
            entry.callback.AddListener(data => callback(data));
            trigger.triggers.Add(entry);
        }
    }
}
