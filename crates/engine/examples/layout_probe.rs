//! Layout & round-trip fidelity probe for PageDesk.
//!
//! Opens a `.docx` file with the exact Rust layout/render engine used by PageDesk Android,
//! renders every page to PNG, exports PDF, and performs open→edit→save round-trips so the
//! output can be compared page-for-page against real Microsoft Word.
//!
//! Set `WORDCRAFT_FONT_DIR=<path-to-android-docfonts>` to simulate Android's exact bundled
//! font environment (excluding Windows system fonts like proprietary Arial/Calibri/Times New Roman).

use std::env;
use std::fs;
use std::path::PathBuf;

use serde_json::json;
use wordcraft_engine::render::{self, RenderOptions};
use wordcraft_engine::{Session, io};
use wordcraft_fonts::FontDb;

fn main() -> Result<(), Box<dyn std::error::Error>> {
    let args: Vec<String> = env::args().collect();
    if args.len() < 3 {
        eprintln!("Usage: layout_probe <input.docx> <out_dir> [--dpi 150] [--roundtrip]");
        std::process::exit(2);
    }
    let input = PathBuf::from(&args[1]);
    let out_dir = PathBuf::from(&args[2]);
    let mut dpi: f32 = 150.0;
    let mut roundtrip = false;
    let mut i = 3;
    while i < args.len() {
        match args[i].as_str() {
            "--dpi" if i + 1 < args.len() => {
                dpi = args[i + 1].parse().unwrap_or(150.0);
                i += 2;
            }
            "--roundtrip" => {
                roundtrip = true;
                i += 1;
            }
            _ => i += 1,
        }
    }

    fs::create_dir_all(&out_dir)?;

    let bytes = fs::read(&input)?;
    let name = input.file_name().and_then(|s| s.to_str()).unwrap_or("doc.docx");
    let doc = io::open_bytes(name, &bytes)?;
    let mut session = Session::new(doc);

    let layout = session.layout();
    let scale = dpi / 72.0;
    let mut opts = RenderOptions::default();
    opts.display.dim_header = false;
    opts.display.placeholders = false;

    let mut page_entries = Vec::new();
    for (idx, page) in layout.pages.iter().enumerate() {
        let rendered = render::render_page(&session.doc, page, scale, &opts);
        let png = rendered.to_png();
        let png_path = out_dir.join(format!("pagedesk_page_{}.png", idx + 1));
        fs::write(&png_path, png)?;
        page_entries.push(json!({
            "page": idx + 1,
            "width_pt": page.w,
            "height_pt": page.h,
            "px_width": rendered.width,
            "px_height": rendered.height,
        }));
    }

    // Export PDF using PageDesk's exact PDF exporter
    let pdf_bytes = io::save_bytes("export.pdf", &session.doc)?;
    fs::write(out_dir.join("pagedesk_export.pdf"), pdf_bytes)?;

    // Round-trip save check: (1) pure open->save, (2) edit-and-restore->save
    if roundtrip {
        let rt_bytes = io::save_bytes("roundtrip.docx", &session.doc)?;
        fs::write(out_dir.join("roundtrip_save.docx"), rt_bytes)?;

        // Perform a real editor mutation (insert space + backspace) to exercise the live edit path
        let _ = session.run("text.insert", &json!({"text": " "}));
        let _ = session.run("text.backspace", &json!({}));
        let edited_bytes = io::save_bytes("roundtrip_edited.docx", &session.doc)?;
        fs::write(out_dir.join("roundtrip_edited.docx"), edited_bytes)?;
    }

    let loaded_families = FontDb::global().families();
    let meta = json!({
        "input": input.to_string_lossy(),
        "dpi": dpi,
        "font_dir_override": env::var("WORDCRAFT_FONT_DIR").ok(),
        "font_family_count": loaded_families.len(),
        "has_windows_arial": loaded_families.iter().any(|f| f.eq_ignore_ascii_case("Arial")),
        "has_liberation_sans": loaded_families.iter().any(|f| f.eq_ignore_ascii_case("Liberation Sans")),
        "has_carlito": loaded_families.iter().any(|f| f.eq_ignore_ascii_case("Carlito")),
        "has_caladea": loaded_families.iter().any(|f| f.eq_ignore_ascii_case("Caladea")),
        "page_count": layout.pages.len(),
        "pages": page_entries,
    });
    fs::write(out_dir.join("pagedesk_meta.json"), serde_json::to_string_pretty(&meta)?)?;
    println!("OK pages={} dpi={} fonts={}", layout.pages.len(), dpi, loaded_families.len());
    Ok(())
}
