import AppIntents
import Foundation
import UniformTypeIdentifiers

struct LookupScreenshotIntent: AppIntent {
    static let title: LocalizedStringResource = "Tra đáp án từ ảnh"
    static let description: IntentDescription? = "Đọc câu hỏi trong ảnh và trả về đáp án gợi ý bằng tiếng Việt."

    @Parameter(title: "Ảnh chụp màn hình", supportedContentTypes: [.image])
    var screenshot: IntentFile

    static var parameterSummary: some ParameterSummary {
        Summary("Tra đáp án từ \(\.$screenshot)")
    }

    func perform() async throws -> some IntentResult & ReturnsValue<String> {
        guard let imageType = screenshot.availableContentTypes.first(where: { $0.conforms(to: .image) }) else {
            throw ScreenshotOCR.RecognitionError.invalidImage
        }
        let data = try await screenshot.data(contentType: imageType)
        let question = try await ScreenshotOCR.recognize(data)
        let answer = try await AnswerService.suggest(for: question)
        return .result(value: answer)
    }
}
