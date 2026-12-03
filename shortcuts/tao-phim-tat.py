"""Tạo tệp Phím tắt SnapAnswer từ câu lệnh tiếng Việt trong kho."""

import argparse
from pathlib import Path
import plistlib


def action(identifier, **parameters):
    return {
        "WFWorkflowActionIdentifier": identifier,
        "WFWorkflowActionParameters": parameters,
    }


def output_of(workflow_action, name):
    return {
        "Type": "ActionOutput",
        "OutputUUID": workflow_action["WFWorkflowActionParameters"]["UUID"],
        "OutputName": name,
    }


def as_attachment(output):
    return {"WFSerializationType": "WFTextTokenAttachment", "Value": output}


def as_text(output, prefix=""):
    # Apple lưu vị trí biến theo đơn vị UTF-16 trong chuỗi.
    position = len(prefix.encode("utf-16-le")) // 2
    return {
        "WFSerializationType": "WFTextTokenString",
        "Value": {
            "string": prefix + "\ufffc",
            "attachmentsByRange": {f"{{{position}, 1}}": output},
        },
    }


def build_shortcut(prompt, on_device=False):
    screenshot = action(
        "is.workflow.actions.takescreenshot",
        UUID="1036E78C-577B-4346-8BB5-1479DB0E3BE7",
    )
    extract_text = action(
        "is.workflow.actions.extracttextfromimage",
        UUID="8CB6E3DA-6F04-44F7-8186-801263E9EA38",
        WFImage=as_attachment(output_of(screenshot, "Screenshot")),
    )
    recognized_text = output_of(extract_text, "Text from Image")
    if on_device:
        ask_model = action(
            "is.workflow.actions.askllm",
            UUID="B0AC39EB-9665-4564-A012-2AFDFDCF13BB",
            WFLLMModel="Apple Intelligence on Device",
            WFLLMPrompt=as_text(recognized_text, prompt),
            WFGenerativeResultType="Text",
            FollowUp=False,
        )
        name = "SnapAnswer Nhanh"
        model_steps = [ask_model]
        answer = output_of(ask_model, "Response")
    else:
        name = "SnapAnswer AI"
        model_steps, answer = chatgpt_steps(recognized_text, prompt)

    show_result = action("is.workflow.actions.showresult", Text=as_text(answer))
    return {
        "WFWorkflowName": name,
        "WFWorkflowClientVersion": "3036.0.4",
        "WFWorkflowMinimumClientVersion": 900,
        "WFWorkflowMinimumClientVersionString": "900",
        "WFWorkflowIcon": {
            "WFWorkflowIconGlyphNumber": 59511,
            "WFWorkflowIconStartColor": 2071128575,
        },
        "WFWorkflowTypes": [],
        "WFWorkflowImportQuestions": [],
        "WFWorkflowInputContentItemClasses": [],
        "WFWorkflowActions": [screenshot, extract_text, *model_steps, show_result],
    }


def chatgpt_steps(recognized_text, prompt):
    compose_prompt = action(
        "is.workflow.actions.gettext",
        UUID="F71B4ADD-7CD6-4EA5-A180-0A55B5819BD2",
        WFTextActionText=as_text(recognized_text, prompt),
    )
    ask_chatgpt = action(
        "com.openai.chat.AskIntent",
        UUID="B0AC39EB-9665-4564-A012-2AFDFDCF13BB",
        AppIntentDescriptor={
            "AppIntentIdentifier": "AskIntent",
            "BundleIdentifier": "com.openai.chat",
            "Name": "ChatGPT",
            "TeamIdentifier": "2DC432GLL2",
        },
        prompt=as_text(output_of(compose_prompt, "Text")),
        newChat=True,
        continuous=False,
        ShowWhenRun=False,
    )
    return [compose_prompt, ask_chatgpt], output_of(ask_chatgpt, "Ask ChatGPT")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path, help="Đường dẫn tệp .shortcut chưa ký")
    parser.add_argument("--on-device", action="store_true", help="Tạo bản dùng Apple Intelligence trên iPhone")
    args = parser.parse_args()

    prompt_file = "cau-lenh-nhanh.txt" if args.on_device else "cau-lenh.txt"
    prompt = Path(__file__).with_name(prompt_file).read_text(encoding="utf-8")
    workflow = build_shortcut(prompt.rstrip() + "\n\n", on_device=args.on_device)
    with args.output.open("wb") as output_file:
        plistlib.dump(workflow, output_file, fmt=plistlib.FMT_BINARY)


if __name__ == "__main__":
    main()
