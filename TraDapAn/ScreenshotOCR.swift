import Foundation
import ImageIO
import Vision

enum ScreenshotOCR {
    static func recognize(_ data: Data) async throws -> String {
        let worker = Task.detached(priority: .userInitiated) {
            try recognizeImage(data)
        }
        return try await withTaskCancellationHandler {
            try await worker.value
        } onCancel: {
            worker.cancel()
        }
    }

    private static func recognizeImage(_ data: Data) throws -> String {
        try Task.checkCancellation()
        guard let source = CGImageSourceCreateWithData(data as CFData, nil),
              let image = CGImageSourceCreateThumbnailAtIndex(source, 0, [
                  kCGImageSourceCreateThumbnailFromImageAlways: true,
                  kCGImageSourceCreateThumbnailWithTransform: true,
                  kCGImageSourceThumbnailMaxPixelSize: 3_200
              ] as CFDictionary) else {
            throw RecognitionError.invalidImage
        }

        let request = VNRecognizeTextRequest()
        request.recognitionLevel = .accurate
        request.usesLanguageCorrection = true
        request.automaticallyDetectsLanguage = true
        if let supported = try? request.supportedRecognitionLanguages() {
            let preferred = ["vi", "en"].compactMap { language in
                supported.first { $0 == language || $0.hasPrefix("\(language)-") }
            }
            if !preferred.isEmpty {
                request.recognitionLanguages = preferred
            }
        }

        try VNImageRequestHandler(cgImage: image).perform([request])
        try Task.checkCancellation()
        let text = (request.results ?? [])
            .compactMap { $0.topCandidates(1).first?.string }
            .joined(separator: "\n")
            .trimmingCharacters(in: .whitespacesAndNewlines)

        guard !text.isEmpty else { throw RecognitionError.noText }
        return text
    }

    enum RecognitionError: LocalizedError {
        case invalidImage
        case noText

        var errorDescription: String? {
            switch self {
            case .invalidImage:
                "Không đọc được ảnh này. Hãy chọn một ảnh chụp màn hình khác."
            case .noText:
                "Không tìm thấy chữ trong ảnh. Hãy thử ảnh rõ hơn hoặc cắt sát câu hỏi."
            }
        }
    }
}
