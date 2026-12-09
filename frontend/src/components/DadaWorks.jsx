import React, { useState, useEffect } from "react";
import { fetchBootstrapApi } from "../api";
import { 
  Award, 
  MapPin, 
  Calendar, 
  CheckCircle2, 
  Eye, 
  X, 
  Layers,
  GraduationCap,
  TreePine,
  Building2,
  Sparkles
} from "lucide-react";

export default function DadaWorks() {
  const [selectedWork, setSelectedWork] = useState(null);
  const [activeFilter, setActiveFilter] = useState("all");
  const [works, setWorks] = useState([]);
  const [config, setConfig] = useState({});
  const [stats, setStats] = useState({ resolved: 0, total: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchBootstrapApi()
      .then((res) => {
        setWorks(res.works || []);
        setConfig(res.config || {});
        setStats(res.stats || { resolved: 0, total: 0 });
      })
      .catch((err) => console.error("Bootstrap error:", err))
      .finally(() => setLoading(false));
  }, []);

  const dynamicTags = Array.from(new Set(works.map((w) => w.filter_tag || w.category).filter(Boolean)));
  const filteredWorks = activeFilter === "all"
    ? works
    : works.filter((w) => (w.filter_tag || w.category) === activeFilter);

  const resolveImageSrc = (work) => {
    if (work.image_base64) return `data:image/jpeg;base64,${work.image_base64}`;
    return work.image || "/assets/media_1791609554510.png";
  };

  const leaderLogoSrc = config.leader_logo_base64
    ? `data:image/jpeg;base64,${config.leader_logo_base64}`
    : "/assets/media_1791609554510.png";

  return (
    <div className="w-full max-w-[1700px] mx-auto px-4 sm:px-8 py-5 pb-20">
      {/* Full Widescreen Executive Banner */}
      <div className="bg-gradient-to-r from-slate-900 via-slate-800 to-stone-900 rounded-3xl p-6 sm:p-8 text-white shadow-md mb-6 relative overflow-hidden border border-slate-700">
        <div className="flex flex-col lg:flex-row items-center justify-between gap-6">
          <div className="flex items-center gap-5">
            <img 
              src={leaderLogoSrc} 
              alt={config.leader_name || "मा. वैभव दादा पाटील"} 
              className="w-20 h-20 sm:w-24 sm:h-24 rounded-full border-2 border-orange-500 shadow-md object-cover bg-white"
            />
            <div>
              <div className="inline-flex items-center gap-1.5 bg-orange-500/20 text-orange-300 text-xs font-bold px-3 py-1 rounded-full mb-1.5 border border-orange-500/30">
                <Sparkles className="w-3.5 h-3.5" />
                <span>{config.leader_title || "लोकनेते • विटा-खानापूर विधानसभा मतदारसंघ"}</span>
              </div>
              <h2 className="text-2xl sm:text-3xl font-black tracking-tight text-white">
                {config.leader_name || "मा. श्री. वैभव (दादा) पाटील"}
              </h2>
              <p className="text-xs sm:text-sm text-slate-300 font-medium">
                विकासकामे, सामाजिक योगदान व मतदारसंघातील महत्त्वपूर्ण टप्पे
              </p>
            </div>
          </div>

          {/* Quick Stats Grid */}
          <div className="grid grid-cols-3 gap-3 w-full lg:w-auto">
            <div className="bg-white/10 rounded-2xl p-3 sm:p-4 text-center border border-white/10 min-w-[110px]">
              <span className="block text-xl sm:text-2xl font-black text-orange-400">{config.road_km_metric || works.length}</span>
              <span className="text-[11px] text-slate-300 font-medium">किमी रस्ते विकास</span>
            </div>
            <div className="bg-white/10 rounded-2xl p-3 sm:p-4 text-center border border-white/10 min-w-[110px]">
              <span className="block text-xl sm:text-2xl font-black text-orange-400">{config.villages_metric || "४५+"}</span>
              <span className="text-[11px] text-slate-300 font-medium">गावे पाणीपुरवठा</span>
            </div>
            <div className="bg-white/10 rounded-2xl p-3 sm:p-4 text-center border border-white/10 min-w-[110px]">
              <span className="block text-xl sm:text-2xl font-black text-orange-400">{stats.resolved || 0}+</span>
              <span className="text-[11px] text-slate-300 font-medium">तक्रारी निकाली</span>
            </div>
          </div>
        </div>
      </div>

      {/* Dynamic Filter Chips */}
      <div className="flex items-center gap-2 overflow-x-auto pb-2 mb-6 scrollbar-none">
        <button
          onClick={() => setActiveFilter("all")}
          className={`px-4 py-2 rounded-xl text-xs font-bold whitespace-nowrap transition-all flex items-center gap-1.5 ${
            activeFilter === "all"
              ? "bg-orange-600 text-white shadow-xs"
              : "bg-white text-slate-600 hover:bg-slate-100 border border-slate-200"
          }`}
        >
          <Layers className="w-3.5 h-3.5" />
          <span>सर्व विकासकामे ({works.length})</span>
        </button>
        {dynamicTags.map((tag) => (
          <button
            key={tag}
            onClick={() => setActiveFilter(tag)}
            className={`px-4 py-2 rounded-xl text-xs font-bold whitespace-nowrap transition-all flex items-center gap-1.5 ${
              activeFilter === tag
                ? "bg-orange-600 text-white shadow-xs"
                : "bg-white text-slate-600 hover:bg-slate-100 border border-slate-200"
            }`}
          >
            <Award className="w-3.5 h-3.5" />
            <span>{tag}</span>
          </button>
        ))}
      </div>

      {loading && (
        <div className="bg-white rounded-2xl border border-slate-200 p-12 text-center text-xs text-slate-500 mb-6">
          Firebase मधून विकासकामे लोड होत आहेत...
        </div>
      )}

      {/* Full Widescreen 4-Column Grid on Desktop */}
      <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-5">
        {filteredWorks.map((work) => (
          <div 
            key={work.id}
            className="bg-white rounded-2xl border border-slate-200 shadow-xs overflow-hidden hover:shadow-md transition-shadow flex flex-col group"
          >
            {/* Image Container */}
            <div className="relative aspect-[16/11] overflow-hidden bg-slate-900 cursor-pointer" onClick={() => setSelectedWork(work)}>
              <img 
                src={resolveImageSrc(work)} 
                alt={work.title} 
                className="w-full h-full object-cover group-hover:scale-102 transition-transform duration-300"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/20 to-transparent"></div>
              
              <div className="absolute top-3 left-3">
                <span className="bg-slate-900/85 backdrop-blur-sm text-white text-[10px] font-bold px-2.5 py-0.5 rounded-full border border-white/20">
                  {work.category}
                </span>
              </div>

              <div className="absolute bottom-3 left-3 right-3 text-white">
                <div className="flex items-center gap-2 text-[10px] text-orange-200 font-medium mb-1">
                  <span className="flex items-center gap-1">
                    <Calendar className="w-3 h-3" />
                    <span>{work.date}</span>
                  </span>
                  <span>•</span>
                  <span className="flex items-center gap-1 line-clamp-1">
                    <MapPin className="w-3 h-3" />
                    <span>{work.location}</span>
                  </span>
                </div>
                <h3 className="text-xs sm:text-sm font-bold leading-snug drop-shadow-xs line-clamp-2">
                  {work.title}
                </h3>
              </div>

              <button 
                onClick={(e) => { e.stopPropagation(); setSelectedWork(work); }}
                className="absolute top-3 right-3 bg-black/60 hover:bg-black/90 text-white p-1.5 rounded-full backdrop-blur-sm transition-colors"
                title="सविस्तर पहा"
              >
                <Eye className="w-3.5 h-3.5" />
              </button>
            </div>

            {/* Content & Observations */}
            <div className="p-4 flex-1 flex flex-col justify-between space-y-3">
              <div>
                <div className="text-[10px] font-bold text-orange-700 uppercase tracking-wider mb-1">
                  मराठीतील विशेष निरीक्षण:
                </div>
                <p className="text-xs text-slate-700 leading-relaxed bg-slate-50 p-2.5 rounded-xl border border-slate-100 line-clamp-4">
                  {work.observation}
                </p>
              </div>

              {/* Highlights */}
              <div>
                <div className="text-[11px] font-bold text-slate-800 mb-1">
                  प्रमुख वैशिष्ट्ये:
                </div>
                <ul className="space-y-1">
                  {work.highlights.slice(0, 3).map((hl, i) => (
                    <li key={i} className="text-[11px] text-slate-600 flex items-start gap-1.5">
                      <CheckCircle2 className="w-3 h-3 text-emerald-600 mt-0.5 flex-shrink-0" />
                      <span className="line-clamp-1">{hl}</span>
                    </li>
                  ))}
                </ul>
              </div>

              <div className="pt-2 border-t border-slate-100 flex items-center justify-between text-xs">
                <span className="text-[10px] text-slate-500 font-medium">
                  {work.impact}
                </span>
                <button
                  onClick={() => setSelectedWork(work)}
                  className="font-bold text-orange-600 hover:text-orange-700 flex items-center gap-1"
                >
                  <span>सविस्तर</span>
                  <span>→</span>
                </button>
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* Modal Lightbox */}
      {selectedWork && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 sm:p-6 bg-black/80 backdrop-blur-sm animate-fadeIn">
          <div className="bg-white rounded-3xl max-w-3xl w-full overflow-hidden shadow-2xl border border-slate-300 max-h-[92vh] flex flex-col">
            <div className="relative aspect-[16/10] sm:aspect-[16/9] bg-black">
              <img 
                src={resolveImageSrc(selectedWork)} 
                alt={selectedWork.title} 
                className="w-full h-full object-contain"
              />
              <button
                onClick={() => setSelectedWork(null)}
                className="absolute top-4 right-4 bg-black/60 hover:bg-black/90 text-white p-2 rounded-full transition-colors"
              >
                <X className="w-5 h-5" />
              </button>
              <div className="absolute bottom-3 left-4">
                <span className="bg-orange-600 text-white text-xs font-bold px-3 py-1 rounded-full">
                  {selectedWork.category}
                </span>
              </div>
            </div>

            <div className="p-5 sm:p-6 overflow-y-auto space-y-3.5">
              <div>
                <div className="flex items-center gap-2 text-xs font-bold text-slate-500 mb-1">
                  <Calendar className="w-3.5 h-3.5" />
                  <span>{selectedWork.date}</span>
                  <span>•</span>
                  <MapPin className="w-3.5 h-3.5" />
                  <span>{selectedWork.location}</span>
                </div>
                <h3 className="text-base sm:text-lg font-black text-slate-900 leading-snug">
                  {selectedWork.title}
                </h3>
              </div>

              <div className="bg-orange-50/70 border border-orange-200 rounded-2xl p-4">
                <h4 className="text-xs font-bold text-orange-900 uppercase tracking-wide mb-1">
                  मा. दादांचे योगदान व प्रत्यक्ष निरीक्षण:
                </h4>
                <p className="text-xs sm:text-sm text-slate-800 leading-relaxed font-medium">
                  {selectedWork.observation}
                </p>
              </div>

              <div>
                <h4 className="text-xs font-bold text-slate-700 uppercase tracking-wide mb-2">
                  महत्त्वाचे पैलू:
                </h4>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                  {selectedWork.highlights.map((hl, i) => (
                    <div key={i} className="bg-slate-50 p-2.5 rounded-xl border border-slate-200 text-xs text-slate-700 flex items-start gap-1.5">
                      <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 mt-0.5 flex-shrink-0" />
                      <span>{hl}</span>
                    </div>
                  ))}
                </div>
              </div>

              <div className="pt-2 text-center">
                <button
                  onClick={() => setSelectedWork(null)}
                  className="btn-press bg-slate-900 text-white text-xs sm:text-sm font-bold py-2.5 px-6 rounded-xl"
                >
                  बंद करा
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
