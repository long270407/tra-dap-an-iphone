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


def text_token(text):
    return {"WFSerializationType": "WFTextTokenString", "Value": {"string": text}}


def dictionary_field(fields):
    return {
        "WFSerializationType": "WFDictionaryFieldValue",
        "Value": {
            "WFDictionaryFieldValueItems": [
                {"WFKey": text_token(key), **dictionary_item(value)}
                for key, value in fields.items()
            ],
        },
    }


def dictionary_item(value):
    if isinstance(value, int):
        return {"WFItemType": 3, "WFValue": text_token(str(value))}
    if isinstance(value, list):
        return {
            "WFItemType": 2,
            "WFValue": {
                "WFSerializationType": "WFArrayParameterState",
                "Value": [dictionary_item(item) for item in value],
            },
        }
    if isinstance(value, dict) and "WFSerializationType" not in value:
        return {
            "WFItemType": 1,
            "WFValue": {
                "WFSerializationType": "WFDictionaryFieldValue",
                "Value": dictionary_field(value),
            },
        }
    return {"WFItemType": 0, "WFValue": text_token(value) if isinstance(value, str) else value}


def build_shortcut(prompt, on_device=False, groq=False, chatgpt_fast=False):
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
    import_questions = []
    if groq:
        name = "SnapAnswer Groq"
        model_steps, answer = groq_steps(recognized_text, prompt)
        import_questions = [{
            "ActionIndex": 2,
            "Category": "Parameter",
            "ParameterKey": "WFTextActionText",
            "Text": "Dán khóa API Groq của bạn. Phím tắt lưu khóa này và gửi chữ đọc từ màn hình đến api.groq.com khi chạy.",
        }]
    elif on_device:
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
        name = "SnapAnswer ChatGPT Gọn" if chatgpt_fast else "SnapAnswer AI"
        model_steps, answer = chatgpt_steps(recognized_text, prompt, direct=chatgpt_fast)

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
        "WFWorkflowImportQuestions": import_questions,
        "WFWorkflowInputContentItemClasses": [],
        "WFWorkflowActions": [screenshot, extract_text, *model_steps, show_result],
    }


def dictionary_lookup(source, key, step_id):
    return action(
        "is.workflow.actions.getvalueforkey",
        UUID=step_id,
        WFDictionaryKey=key,
        WFInput=as_attachment(source),
    )


def groq_steps(recognized_text, prompt):
    api_key = action(
        "is.workflow.actions.gettext",
        UUID="43B9312E-EF77-4DB4-A8BD-27B51D39A02E",
        WFTextActionText="NHAP_KHOA_GROQ",
    )
    request = action(
        "is.workflow.actions.downloadurl",
        UUID="6834E7AE-B6CC-44B3-8139-17721DD7019C",
        WFURL="https://api.groq.com/openai/v1/chat/completions",
        WFHTTPMethod="POST",
        ShowHeaders=True,
        WFHTTPHeaders=dictionary_field({"Authorization": as_text(output_of(api_key, "Text"), "Bearer ")}),
        WFHTTPBodyType="JSON",
        WFJSONValues=dictionary_field({
            "model": "openai/gpt-oss-20b",
            "reasoning_effort": "low",
            "max_completion_tokens": 384,
            "messages": [{"role": "user", "content": as_text(recognized_text, prompt)}],
        }),
    )
    choices = dictionary_lookup(output_of(request, "Contents of URL"), "choices", "EEBD5F6A-0E13-4404-BF84-709F33116B8F")
    first_choice = action(
        "is.workflow.actions.getitemfromlist",
        UUID="083C9ED7-6062-4A4A-8D3B-1B5AA4407126",
        WFItemSpecifier="First Item",
        WFInput=as_attachment(output_of(choices, "Dictionary Value")),
    )
    message = dictionary_lookup(output_of(first_choice, "Item from List"), "message", "4349E94C-A577-42D4-889E-3793D9EFBC5D")
    answer = dictionary_lookup(output_of(message, "Dictionary Value"), "content", "0B8B4EF0-DEE7-4FAC-B29B-A1EC640179A1")
    return [api_key, request, choices, first_choice, message, answer], output_of(answer, "Dictionary Value")


def chatgpt_steps(recognized_text, prompt, direct=False):
    prompt_input = as_text(recognized_text, prompt)
    steps = []
    if not direct:
        compose_prompt = action(
            "is.workflow.actions.gettext",
            UUID="F71B4ADD-7CD6-4EA5-A180-0A55B5819BD2",
            WFTextActionText=prompt_input,
        )
        steps.append(compose_prompt)
        prompt_input = as_text(output_of(compose_prompt, "Text"))

    ask_chatgpt = action(
        "com.openai.chat.AskIntent",
        UUID="B0AC39EB-9665-4564-A012-2AFDFDCF13BB",
        AppIntentDescriptor={
            "AppIntentIdentifier": "AskIntent",
            "BundleIdentifier": "com.openai.chat",
            "Name": "ChatGPT",
            "TeamIdentifier": "2DC432GLL2",
        },
        prompt=prompt_input,
        newChat=True,
        continuous=False,
        ShowWhenRun=False,
    )
    steps.append(ask_chatgpt)
    return steps, output_of(ask_chatgpt, "Ask ChatGPT")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("output", type=Path, help="Đường dẫn tệp .shortcut chưa ký")
    model = parser.add_mutually_exclusive_group()
    model.add_argument("--on-device", action="store_true", help="Tạo bản dùng Apple Intelligence trên iPhone")
    model.add_argument("--groq", action="store_true", help="Tạo bản dùng Groq cho iPhone đời cũ")
    model.add_argument("--chatgpt-fast", action="store_true", help="Tạo bản ChatGPT chỉ hiện chữ cái đáp án")
    args = parser.parse_args()

    if args.chatgpt_fast:
        prompt_file = "cau-lenh-chatgpt-gon.txt"
    elif args.on_device or args.groq:
        prompt_file = "cau-lenh-nhanh.txt"
    else:
        prompt_file = "cau-lenh.txt"
    prompt = Path(__file__).with_name(prompt_file).read_text(encoding="utf-8")
    workflow = build_shortcut(
        prompt.rstrip() + "\n\n",
        on_device=args.on_device,
        groq=args.groq,
        chatgpt_fast=args.chatgpt_fast,
    )
    with args.output.open("wb") as output_file:
        plistlib.dump(workflow, output_file, fmt=plistlib.FMT_BINARY)


if __name__ == "__main__":
    main()
