import PhotosUI
import SwiftUI

struct ContentView: View {
    @State private var photo: PhotosPickerItem?
    @State private var question = ""
    @State private var answer: String?
    @State private var errorMessage: String?
    @State private var activity: String?

    private var editableQuestion: Binding<String> {
        Binding(get: { question }, set: { newValue in
            question = newValue
            answer = nil
            errorMessage = nil
        })
    }

    var body: some View {
        NavigationStack {
            Form {
                Section {
                    PhotosPicker(selection: $photo, matching: .images) {
                        Label("Chọn ảnh chụp màn hình", systemImage: "photo.on.rectangle")
                    }
                    .disabled(activity != nil)
                } footer: {
                    Text("Chọn ảnh có một câu hỏi và đầy đủ các phương án.")
                }

                Section("Câu hỏi") {
                    TextField("Nhập hoặc sửa chữ nhận dạng", text: editableQuestion, axis: .vertical)
                        .lineLimit(4...10)
                        .disabled(activity != nil)

                    Button("Tra đáp án", systemImage: "magnifyingglass") {
                        Task { await suggestAnswer() }
                    }
                    .disabled(activity != nil || question.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
                }

                if let activity {
                    Section {
                        ProgressView(activity)
                    }
                }

                if let errorMessage {
                    Section {
                        Label(errorMessage, systemImage: "info.circle")
                    }
                }

                if let answer {
                    Section {
                        Text(answer)
                            .textSelection(.enabled)
                    } header: {
                        Text("Đáp án gợi ý")
                    } footer: {
                        Text("Hãy đối chiếu gợi ý với đề trước khi chọn.")
                    }
                }
            }
            .navigationTitle("Tra đáp án")
            .task(id: photo) {
                if let photo {
                    await readPhoto(photo)
                }
            }
        }
    }

    private func readPhoto(_ photo: PhotosPickerItem) async {
        activity = "Đang đọc ảnh…"
        question = ""
        answer = nil
        errorMessage = nil
        defer { activity = nil }

        do {
            guard let data = try await photo.loadTransferable(type: Data.self) else {
                throw ScreenshotOCR.RecognitionError.invalidImage
            }
            question = try await ScreenshotOCR.recognize(data)
            await suggestAnswer()
        } catch is CancellationError {
        } catch {
            if !Task.isCancelled {
                errorMessage = error.localizedDescription
            }
        }
    }

    private func suggestAnswer() async {
        activity = "Đang tra đáp án…"
        answer = nil
        errorMessage = nil
        defer { activity = nil }

        do {
            let suggestion = try await AnswerService.suggest(for: question)
            try Task.checkCancellation()
            answer = suggestion
        } catch is CancellationError {
        } catch {
            if !Task.isCancelled {
                errorMessage = error.localizedDescription
            }
        }
    }
}
