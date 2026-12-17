package io.github.partmeai.ollama.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.FormHttpMessageConverter;
import org.springframework.util.Assert;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 封装语音接口的 HTTP 调用及其请求响应对象。
 *
 * <p>在 HTTP 边界定义语音接口的路径和协议对象，供上层客户端或模型处理输入参数和服务响应。
 *
 * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
 * @since 2024-07-03
 */
public class EdgeTtsAudioApi {

    /**
     * 发送同步 HTTP 请求的客户端。
     */
    private final RestClient restClient;

    /**
     * 发送异步或流式 HTTP 请求的客户端。
     */
    private final WebClient webClient;

    /**
     * Create an new audio api.
     */
    public EdgeTtsAudioApi() {
        this(ApiUtils.DEFAULT_BASE_URL, RestClient.builder(), WebClient.builder(),
                RetryUtils.DEFAULT_RESPONSE_ERROR_HANDLER);
    }

    /**
     * Create an new chat completion api.
     *
     * @param baseUrl              api base URL.
     * @param restClientBuilder    RestClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public EdgeTtsAudioApi(String baseUrl,
                           RestClient.Builder restClientBuilder,
                           ResponseErrorHandler responseErrorHandler) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).messageConverters((x) -> {
            x.add(new FormHttpMessageConverter());
        }).defaultStatusHandler(responseErrorHandler).build();
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    /**
     * Create an new chat completion api.
     *
     * @param baseUrl              api base URL.
     * @param restClientBuilder    RestClient builder.
     * @param webClientBuilder     WebClient builder.
     * @param responseErrorHandler Response error handler.
     */
    public EdgeTtsAudioApi(String baseUrl,
                           RestClient.Builder restClientBuilder,
                           WebClient.Builder webClientBuilder,
                           ResponseErrorHandler responseErrorHandler) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).messageConverters((x) -> {
            x.add(new FormHttpMessageConverter());
        }).defaultStatusHandler(responseErrorHandler).build();
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
    }

    /**
     * Request to generates audio from the input text.
     *
     * <p>在语音合成请求中携带文本、音色、格式及后端支持的其他合成选项。
     *
     * @param text            The input text to convert to speech.
     * @param prompt          用于指导模型处理本次输入的提示
     * @param voice           语音合成使用的音色
     * @param speed           语音播放或合成速度
     * @param temperature     控制输出随机性的采样温度
     * @param topP            核采样所使用的概率阈值
     * @param topK            候选数量上限
     * @param maxRefineTokens 文本细化阶段所允许的最大 token 数
     * @param maxInferTokens  推理所允许的最大 token 数
     * @param textSeed        用于控制文本处理结果的随机种子
     * @param skipRefine      是否跳过文本细化阶段
     * @param stream          是否要求上游以流式响应返回
     * @param customVoice     自定义音色参数
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-07-03
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechRequest(
            @JsonProperty("text") String text,
            @JsonProperty("prompt") String prompt,
            @JsonProperty("voice") String voice,
            @JsonProperty("speed") Integer speed,
            @JsonProperty("temperature") Float temperature,
            @JsonProperty("top_p") Float topP,
            @JsonProperty("top_k") Integer topK,
            @JsonProperty("refine_max_new_token") Integer maxRefineTokens,
            @JsonProperty("infer_max_new_token") Integer maxInferTokens,
            @JsonProperty("text_seed") Float textSeed,
            @JsonProperty("skip_refine") Integer skipRefine,
            @JsonProperty("is_stream") Integer stream,
            @JsonProperty("custom_voice") Integer customVoice) {

        /**
         * 使用传入的参数初始化 {@code SpeechRequest}。
         *
         * @param text 待处理的文本内容
         */
        public SpeechRequest(String text) {
            this(text, null, null, null, null, null, null, null, null, null, null, null, null);
        }

        /**
         * The voice to use for synthesis.
         *
         * <p>保存音色的 API 编码，供合成请求选择相应的朗读声音。
         *
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-07-03
         */
        public enum Voice {

            /**
             * 语音合成可选音色 {@code af-ZA-AdriNeural}。
             */
            af_ZA_AdriNeural("af-ZA-AdriNeural", "Female"),
            /**
             * 语音合成可选音色 {@code af-ZA-WillemNeural}。
             */
            af_ZA_WillemNeural("af-ZA-WillemNeural", "Male"),
            /**
             * 语音合成可选音色 {@code am-ET-AmehaNeural}。
             */
            am_ET_AmehaNeural("am-ET-AmehaNeural", "Male"),
            /**
             * 语音合成可选音色 {@code am-ET-MekdesNeural}。
             */
            am_ET_MekdesNeural("am-ET-MekdesNeural", "Female"),

            ;
            /*

            Name: am-ET-AmehaNeural
            Gender: Male

            Name: am-ET-MekdesNeural
            Gender: Female

            Name: ar-AE-FatimaNeural
            Gender: Female

            Name: ar-AE-HamdanNeural
            Gender: Male

            Name: ar-BH-AliNeural
            Gender: Male

            Name: ar-BH-LailaNeural
            Gender: Female

            Name: ar-DZ-AminaNeural
            Gender: Female

            Name: ar-DZ-IsmaelNeural
            Gender: Male

            Name: ar-EG-SalmaNeural
            Gender: Female

            Name: ar-EG-ShakirNeural
            Gender: Male

            Name: ar-IQ-BasselNeural
            Gender: Male

            Name: ar-IQ-RanaNeural
            Gender: Female

            Name: ar-JO-SanaNeural
            Gender: Female

            Name: ar-JO-TaimNeural
            Gender: Male

            Name: ar-KW-FahedNeural
            Gender: Male

            Name: ar-KW-NouraNeural
            Gender: Female

            Name: ar-LB-LaylaNeural
            Gender: Female

            Name: ar-LB-RamiNeural
            Gender: Male

            Name: ar-LY-ImanNeural
            Gender: Female

            Name: ar-LY-OmarNeural
            Gender: Male

            Name: ar-MA-JamalNeural
            Gender: Male

            Name: ar-MA-MounaNeural
            Gender: Female

            Name: ar-OM-AbdullahNeural
            Gender: Male

            Name: ar-OM-AyshaNeural
            Gender: Female

            Name: ar-QA-AmalNeural
            Gender: Female

            Name: ar-QA-MoazNeural
            Gender: Male

            Name: ar-SA-HamedNeural
            Gender: Male

            Name: ar-SA-ZariyahNeural
            Gender: Female

            Name: ar-SY-AmanyNeural
            Gender: Female

            Name: ar-SY-LaithNeural
            Gender: Male

            Name: ar-TN-HediNeural
            Gender: Male

            Name: ar-TN-ReemNeural
            Gender: Female

            Name: ar-YE-MaryamNeural
            Gender: Female

            Name: ar-YE-SalehNeural
            Gender: Male

            Name: az-AZ-BabekNeural
            Gender: Male

            Name: az-AZ-BanuNeural
            Gender: Female

            Name: bg-BG-BorislavNeural
            Gender: Male

            Name: bg-BG-KalinaNeural
            Gender: Female

            Name: bn-BD-NabanitaNeural
            Gender: Female

            Name: bn-BD-PradeepNeural
            Gender: Male

            Name: bn-IN-BashkarNeural
            Gender: Male

            Name: bn-IN-TanishaaNeural
            Gender: Female

            Name: bs-BA-GoranNeural
            Gender: Male

            Name: bs-BA-VesnaNeural
            Gender: Female

            Name: ca-ES-EnricNeural
            Gender: Male

            Name: ca-ES-JoanaNeural
            Gender: Female

            Name: cs-CZ-AntoninNeural
            Gender: Male

            Name: cs-CZ-VlastaNeural
            Gender: Female

            Name: cy-GB-AledNeural
            Gender: Male

            Name: cy-GB-NiaNeural
            Gender: Female

            Name: da-DK-ChristelNeural
            Gender: Female

            Name: da-DK-JeppeNeural
            Gender: Male

            Name: de-AT-IngridNeural
            Gender: Female

            Name: de-AT-JonasNeural
            Gender: Male

            Name: de-CH-JanNeural
            Gender: Male

            Name: de-CH-LeniNeural
            Gender: Female

            Name: de-DE-AmalaNeural
            Gender: Female

            Name: de-DE-ConradNeural
            Gender: Male

            Name: de-DE-FlorianMultilingualNeural
            Gender: Male

            Name: de-DE-KatjaNeural
            Gender: Female

            Name: de-DE-KillianNeural
            Gender: Male

            Name: de-DE-SeraphinaMultilingualNeural
            Gender: Female

            Name: el-GR-AthinaNeural
            Gender: Female

            Name: el-GR-NestorasNeural
            Gender: Male

            Name: en-AU-NatashaNeural
            Gender: Female

            Name: en-AU-WilliamNeural
            Gender: Male

            Name: en-CA-ClaraNeural
            Gender: Female

            Name: en-CA-LiamNeural
            Gender: Male

            Name: en-GB-LibbyNeural
            Gender: Female

            Name: en-GB-MaisieNeural
            Gender: Female

            Name: en-GB-RyanNeural
            Gender: Male

            Name: en-GB-SoniaNeural
            Gender: Female

            Name: en-GB-ThomasNeural
            Gender: Male

            Name: en-HK-SamNeural
            Gender: Male

            Name: en-HK-YanNeural
            Gender: Female

            Name: en-IE-ConnorNeural
            Gender: Male

            Name: en-IE-EmilyNeural
            Gender: Female

            Name: en-IN-NeerjaExpressiveNeural
            Gender: Female

            Name: en-IN-NeerjaNeural
            Gender: Female

            Name: en-IN-PrabhatNeural
            Gender: Male

            Name: en-KE-AsiliaNeural
            Gender: Female

            Name: en-KE-ChilembaNeural
            Gender: Male

            Name: en-NG-AbeoNeural
            Gender: Male

            Name: en-NG-EzinneNeural
            Gender: Female

            Name: en-NZ-MitchellNeural
            Gender: Male

            Name: en-NZ-MollyNeural
            Gender: Female

            Name: en-PH-JamesNeural
            Gender: Male

            Name: en-PH-RosaNeural
            Gender: Female

            Name: en-SG-LunaNeural
            Gender: Female

            Name: en-SG-WayneNeural
            Gender: Male

            Name: en-TZ-ElimuNeural
            Gender: Male

            Name: en-TZ-ImaniNeural
            Gender: Female

            Name: en-US-AnaNeural
            Gender: Female

            Name: en-US-AndrewMultilingualNeural
            Gender: Male

            Name: en-US-AndrewNeural
            Gender: Male

            Name: en-US-AriaNeural
            Gender: Female

            Name: en-US-AvaMultilingualNeural
            Gender: Female

            Name: en-US-AvaNeural
            Gender: Female

            Name: en-US-BrianMultilingualNeural
            Gender: Male

            Name: en-US-BrianNeural
            Gender: Male

            Name: en-US-ChristopherNeural
            Gender: Male

            Name: en-US-EmmaMultilingualNeural
            Gender: Female

            Name: en-US-EmmaNeural
            Gender: Female

            Name: en-US-EricNeural
            Gender: Male

            Name: en-US-GuyNeural
            Gender: Male

            Name: en-US-JennyNeural
            Gender: Female

            Name: en-US-MichelleNeural
            Gender: Female

            Name: en-US-RogerNeural
            Gender: Male

            Name: en-US-SteffanNeural
            Gender: Male

            Name: en-ZA-LeahNeural
            Gender: Female

            Name: en-ZA-LukeNeural
            Gender: Male

            Name: es-AR-ElenaNeural
            Gender: Female

            Name: es-AR-TomasNeural
            Gender: Male

            Name: es-BO-MarceloNeural
            Gender: Male

            Name: es-BO-SofiaNeural
            Gender: Female

            Name: es-CL-CatalinaNeural
            Gender: Female

            Name: es-CL-LorenzoNeural
            Gender: Male

            Name: es-CO-GonzaloNeural
            Gender: Male

            Name: es-CO-SalomeNeural
            Gender: Female

            Name: es-CR-JuanNeural
            Gender: Male

            Name: es-CR-MariaNeural
            Gender: Female

            Name: es-CU-BelkysNeural
            Gender: Female

            Name: es-CU-ManuelNeural
            Gender: Male

            Name: es-DO-EmilioNeural
            Gender: Male

            Name: es-DO-RamonaNeural
            Gender: Female

            Name: es-EC-AndreaNeural
            Gender: Female

            Name: es-EC-LuisNeural
            Gender: Male

            Name: es-ES-AlvaroNeural
            Gender: Male

            Name: es-ES-ElviraNeural
            Gender: Female

            Name: es-ES-XimenaNeural
            Gender: Female

            Name: es-GQ-JavierNeural
            Gender: Male

            Name: es-GQ-TeresaNeural
            Gender: Female

            Name: es-GT-AndresNeural
            Gender: Male

            Name: es-GT-MartaNeural
            Gender: Female

            Name: es-HN-CarlosNeural
            Gender: Male

            Name: es-HN-KarlaNeural
            Gender: Female

            Name: es-MX-DaliaNeural
            Gender: Female

            Name: es-MX-JorgeNeural
            Gender: Male

            Name: es-NI-FedericoNeural
            Gender: Male

            Name: es-NI-YolandaNeural
            Gender: Female

            Name: es-PA-MargaritaNeural
            Gender: Female

            Name: es-PA-RobertoNeural
            Gender: Male

            Name: es-PE-AlexNeural
            Gender: Male

            Name: es-PE-CamilaNeural
            Gender: Female

            Name: es-PR-KarinaNeural
            Gender: Female

            Name: es-PR-VictorNeural
            Gender: Male

            Name: es-PY-MarioNeural
            Gender: Male

            Name: es-PY-TaniaNeural
            Gender: Female

            Name: es-SV-LorenaNeural
            Gender: Female

            Name: es-SV-RodrigoNeural
            Gender: Male

            Name: es-US-AlonsoNeural
            Gender: Male

            Name: es-US-PalomaNeural
            Gender: Female

            Name: es-UY-MateoNeural
            Gender: Male

            Name: es-UY-ValentinaNeural
            Gender: Female

            Name: es-VE-PaolaNeural
            Gender: Female

            Name: es-VE-SebastianNeural
            Gender: Male

            Name: et-EE-AnuNeural
            Gender: Female

            Name: et-EE-KertNeural
            Gender: Male

            Name: fa-IR-DilaraNeural
            Gender: Female

            Name: fa-IR-FaridNeural
            Gender: Male

            Name: fi-FI-HarriNeural
            Gender: Male

            Name: fi-FI-NooraNeural
            Gender: Female

            Name: fil-PH-AngeloNeural
            Gender: Male

            Name: fil-PH-BlessicaNeural
            Gender: Female

            Name: fr-BE-CharlineNeural
            Gender: Female

            Name: fr-BE-GerardNeural
            Gender: Male

            Name: fr-CA-AntoineNeural
            Gender: Male

            Name: fr-CA-JeanNeural
            Gender: Male

            Name: fr-CA-SylvieNeural
            Gender: Female

            Name: fr-CA-ThierryNeural
            Gender: Male

            Name: fr-CH-ArianeNeural
            Gender: Female

            Name: fr-CH-FabriceNeural
            Gender: Male

            Name: fr-FR-DeniseNeural
            Gender: Female

            Name: fr-FR-EloiseNeural
            Gender: Female

            Name: fr-FR-HenriNeural
            Gender: Male

            Name: fr-FR-RemyMultilingualNeural
            Gender: Male

            Name: fr-FR-VivienneMultilingualNeural
            Gender: Female

            Name: ga-IE-ColmNeural
            Gender: Male

            Name: ga-IE-OrlaNeural
            Gender: Female

            Name: gl-ES-RoiNeural
            Gender: Male

            Name: gl-ES-SabelaNeural
            Gender: Female

            Name: gu-IN-DhwaniNeural
            Gender: Female

            Name: gu-IN-NiranjanNeural
            Gender: Male

            Name: he-IL-AvriNeural
            Gender: Male

            Name: he-IL-HilaNeural
            Gender: Female

            Name: hi-IN-MadhurNeural
            Gender: Male

            Name: hi-IN-SwaraNeural
            Gender: Female

            Name: hr-HR-GabrijelaNeural
            Gender: Female

            Name: hr-HR-SreckoNeural
            Gender: Male

            Name: hu-HU-NoemiNeural
            Gender: Female

            Name: hu-HU-TamasNeural
            Gender: Male

            Name: id-ID-ArdiNeural
            Gender: Male

            Name: id-ID-GadisNeural
            Gender: Female

            Name: is-IS-GudrunNeural
            Gender: Female

            Name: is-IS-GunnarNeural
            Gender: Male

            Name: it-IT-DiegoNeural
            Gender: Male

            Name: it-IT-ElsaNeural
            Gender: Female

            Name: it-IT-GiuseppeNeural
            Gender: Male

            Name: it-IT-IsabellaNeural
            Gender: Female

            Name: ja-JP-KeitaNeural
            Gender: Male

            Name: ja-JP-NanamiNeural
            Gender: Female

            Name: jv-ID-DimasNeural
            Gender: Male

            Name: jv-ID-SitiNeural
            Gender: Female

            Name: ka-GE-EkaNeural
            Gender: Female

            Name: ka-GE-GiorgiNeural
            Gender: Male

            Name: kk-KZ-AigulNeural
            Gender: Female

            Name: kk-KZ-DauletNeural
            Gender: Male

            Name: km-KH-PisethNeural
            Gender: Male

            Name: km-KH-SreymomNeural
            Gender: Female

            Name: kn-IN-GaganNeural
            Gender: Male

            Name: kn-IN-SapnaNeural
            Gender: Female

            Name: ko-KR-HyunsuNeural
            Gender: Male

            Name: ko-KR-InJoonNeural
            Gender: Male

            Name: ko-KR-SunHiNeural
            Gender: Female

            Name: lo-LA-ChanthavongNeural
            Gender: Male

            Name: lo-LA-KeomanyNeural
            Gender: Female

            Name: lt-LT-LeonasNeural
            Gender: Male

            Name: lt-LT-OnaNeural
            Gender: Female

            Name: lv-LV-EveritaNeural
            Gender: Female

            Name: lv-LV-NilsNeural
            Gender: Male

            Name: mk-MK-AleksandarNeural
            Gender: Male

            Name: mk-MK-MarijaNeural
            Gender: Female

            Name: ml-IN-MidhunNeural
            Gender: Male

            Name: ml-IN-SobhanaNeural
            Gender: Female

            Name: mn-MN-BataaNeural
            Gender: Male

            Name: mn-MN-YesuiNeural
            Gender: Female

            Name: mr-IN-AarohiNeural
            Gender: Female

            Name: mr-IN-ManoharNeural
            Gender: Male

            Name: ms-MY-OsmanNeural
            Gender: Male

            Name: ms-MY-YasminNeural
            Gender: Female

            Name: mt-MT-GraceNeural
            Gender: Female

            Name: mt-MT-JosephNeural
            Gender: Male

            Name: my-MM-NilarNeural
            Gender: Female

            Name: my-MM-ThihaNeural
            Gender: Male

            Name: nb-NO-FinnNeural
            Gender: Male

            Name: nb-NO-PernilleNeural
            Gender: Female

            Name: ne-NP-HemkalaNeural
            Gender: Female

            Name: ne-NP-SagarNeural
            Gender: Male

            Name: nl-BE-ArnaudNeural
            Gender: Male

            Name: nl-BE-DenaNeural
            Gender: Female

            Name: nl-NL-ColetteNeural
            Gender: Female

            Name: nl-NL-FennaNeural
            Gender: Female

            Name: nl-NL-MaartenNeural
            Gender: Male

            Name: pl-PL-MarekNeural
            Gender: Male

            Name: pl-PL-ZofiaNeural
            Gender: Female

            Name: ps-AF-GulNawazNeural
            Gender: Male

            Name: ps-AF-LatifaNeural
            Gender: Female

            Name: pt-BR-AntonioNeural
            Gender: Male

            Name: pt-BR-FranciscaNeural
            Gender: Female

            Name: pt-BR-ThalitaNeural
            Gender: Female

            Name: pt-PT-DuarteNeural
            Gender: Male

            Name: pt-PT-RaquelNeural
            Gender: Female

            Name: ro-RO-AlinaNeural
            Gender: Female

            Name: ro-RO-EmilNeural
            Gender: Male

            Name: ru-RU-DmitryNeural
            Gender: Male

            Name: ru-RU-SvetlanaNeural
            Gender: Female

            Name: si-LK-SameeraNeural
            Gender: Male

            Name: si-LK-ThiliniNeural
            Gender: Female

            Name: sk-SK-LukasNeural
            Gender: Male

            Name: sk-SK-ViktoriaNeural
            Gender: Female

            Name: sl-SI-PetraNeural
            Gender: Female

            Name: sl-SI-RokNeural
            Gender: Male

            Name: so-SO-MuuseNeural
            Gender: Male

            Name: so-SO-UbaxNeural
            Gender: Female

            Name: sq-AL-AnilaNeural
            Gender: Female

            Name: sq-AL-IlirNeural
            Gender: Male

            Name: sr-RS-NicholasNeural
            Gender: Male

            Name: sr-RS-SophieNeural
            Gender: Female

            Name: su-ID-JajangNeural
            Gender: Male

            Name: su-ID-TutiNeural
            Gender: Female

            Name: sv-SE-MattiasNeural
            Gender: Male

            Name: sv-SE-SofieNeural
            Gender: Female

            Name: sw-KE-RafikiNeural
            Gender: Male

            Name: sw-KE-ZuriNeural
            Gender: Female

            Name: sw-TZ-DaudiNeural
            Gender: Male

            Name: sw-TZ-RehemaNeural
            Gender: Female

            Name: ta-IN-PallaviNeural
            Gender: Female

            Name: ta-IN-ValluvarNeural
            Gender: Male

            Name: ta-LK-KumarNeural
            Gender: Male

            Name: ta-LK-SaranyaNeural
            Gender: Female

            Name: ta-MY-KaniNeural
            Gender: Female

            Name: ta-MY-SuryaNeural
            Gender: Male

            Name: ta-SG-AnbuNeural
            Gender: Male

            Name: ta-SG-VenbaNeural
            Gender: Female

            Name: te-IN-MohanNeural
            Gender: Male

            Name: te-IN-ShrutiNeural
            Gender: Female

            Name: th-TH-NiwatNeural
            Gender: Male

            Name: th-TH-PremwadeeNeural
            Gender: Female

            Name: tr-TR-AhmetNeural
            Gender: Male

            Name: tr-TR-EmelNeural
            Gender: Female

            Name: uk-UA-OstapNeural
            Gender: Male

            Name: uk-UA-PolinaNeural
            Gender: Female

            Name: ur-IN-GulNeural
            Gender: Female

            Name: ur-IN-SalmanNeural
            Gender: Male

            Name: ur-PK-AsadNeural
            Gender: Male

            Name: ur-PK-UzmaNeural
            Gender: Female

            Name: uz-UZ-MadinaNeural
            Gender: Female

            Name: uz-UZ-SardorNeural
            Gender: Male

            Name: vi-VN-HoaiMyNeural
            Gender: Female

            Name: vi-VN-NamMinhNeural
            Gender: Male

            Name: zh-CN-XiaoxiaoNeural
            Gender: Female

            Name: zh-CN-XiaoyiNeural
            Gender: Female

            Name: zh-CN-YunjianNeural
            Gender: Male

            Name: zh-CN-YunxiNeural
            Gender: Male

            Name: zh-CN-YunxiaNeural
            Gender: Male

            Name: zh-CN-YunyangNeural
            Gender: Male

            Name: zh-CN-liaoning-XiaobeiNeural
            Gender: Female

            Name: zh-CN-shaanxi-XiaoniNeural
            Gender: Female

            Name: zh-HK-HiuGaaiNeural
            Gender: Female

            Name: zh-HK-HiuMaanNeural
            Gender: Female

            Name: zh-HK-WanLungNeural
            Gender: Male

            Name: zh-TW-HsiaoChenNeural
            Gender: Female

            Name: zh-TW-HsiaoYuNeural
            Gender: Female

            Name: zh-TW-YunJheNeural
            Gender: Male

            Name: zu-ZA-ThandoNeural
            Gender: Female

            Name: zu-ZA-ThembaNeural
            Gender: Male
*/
            /**
             * 当前条目或上游模型的名称。
             */
            public final String name;
            /**
             * 音色所标注的性别信息。
             */
            public final String gender;

            /**
             * 使用传入的参数初始化 {@code Voice}。
             *
             * @param name   当前条目或上游模型的名称
             * @param gender 音色所标注的性别信息
             */
            private Voice(String name, String gender) {
                this.name = name;
                this.gender = gender;
            }

            /**
             * 取得当前条目或上游模型的名称。
             *
             * @return 当前条目或上游模型的名称
             */
            public String getName() {
                return this.name;
            }

        }

    }

    /**
     * 承载合成音频及服务返回的元数据。
     *
     * <p>供调用方读取已经合成的音频、音频文件信息或服务返回的元数据。
     *
     * @param code       响应或业务错误码
     * @param msg        本次传入的文本或消息
     * @param filename   文件名称
     * @param url        请求或资源的访问地址
     * @param audioFiles 服务返回的音频文件信息列表
     * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
     * @since 2024-07-03
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SpeechResponse(
            @JsonProperty("code") Integer code,
            @JsonProperty("msg") String msg,
            @JsonProperty("filename") String filename,
            @JsonProperty("url") String url,
            @JsonProperty("audio_files") List<AudioFile> audioFiles) {

        /**
         * 描述语音合成服务生成的音频文件。
         *
         * <p>描述服务返回的音频产物位置及相关信息，调用方可据其标识或地址定位输出。
         *
         * @param audioDuration 音频时长
         * @param filename      文件名称
         * @param inferenceTime 语音服务报告的推理耗时
         * @param url           请求或资源的访问地址
         * @author <a href="https://github.com/partme-ai">PartMe.AI</a>
         * @since 2024-07-03
         */
        @JsonInclude(JsonInclude.Include.NON_NULL)
        public record AudioFile(
                @JsonProperty("audio_duration") Float audioDuration,
                @JsonProperty("filename") String filename,
                @JsonProperty("inference_time") Float inferenceTime,
                @JsonProperty("url") String url) {
        }

    }

    /**
     * Request to generates audio from the input text.
     *
     * @param speechRequest The request body.
     * @return Response entity containing the audio SpeechResponse.
     */
    public ResponseEntity<SpeechResponse> createSpeech(SpeechRequest speechRequest) {

        Assert.notNull(speechRequest, "The request body can not be null.");
        Assert.isTrue(speechRequest.stream() == 0, "Request must set the steam property to 0.");
        MultiValueMap body = ApiUtils.toMultiValueMap(speechRequest);
        return this.restClient.post()
                .uri("/tts")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .toEntity(SpeechResponse.class);
    }

    /**
     * Streams audio generated from the input text.
     * <p>
     * This method sends a POST request to the OpenAI API to generate audio from the
     * provided text. The audio is streamed back as a Flux of ResponseEntity objects, each
     * containing a byte array of the audio data.
     *
     * @param requestBody The request body containing the details for the audio
     *                    generation, such as the input text, model, voice, and response format.
     * @return A Flux of ResponseEntity objects, each containing a byte array of the audio
     * data.
     */
    public Flux<ResponseEntity<SpeechResponse>> stream(SpeechRequest requestBody) {

        return webClient.post()
                .uri("/tts")
                .body(Mono.just(requestBody), SpeechRequest.class)
                .accept(MediaType.APPLICATION_OCTET_STREAM)
                .exchangeToFlux(clientResponse -> {
                    HttpHeaders headers = clientResponse.headers().asHttpHeaders();
                    return clientResponse.bodyToFlux(SpeechResponse.class)
                            .map(bytes -> ResponseEntity.ok().headers(headers).body(bytes));
                });
    }

}
