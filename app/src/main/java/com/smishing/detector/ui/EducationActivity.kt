package com.smishing.detector.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smishing.detector.R
import com.smishing.detector.databinding.ActivityEducationBinding

class EducationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEducationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEducationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val guides = listOf(
            EducationGuide(
                title = "What is Smishing?",
                emoji = "📱",
                summary = "SMS phishing — the #1 mobile threat",
                content = "Smishing is a form of phishing attack that uses text messages (SMS) to trick recipients into revealing personal information, clicking malicious links, or sending money to fraudsters.\n\nUnlike email phishing, smishing exploits the trust people place in text messages. Attackers know that SMS open rates exceed 90%, making it an extremely effective attack vector.\n\nSmishing attacks typically create a sense of urgency — \"Your account will be suspended\" or \"You've won a prize\" — to pressure victims into acting quickly before they can think critically about the message."
            ),
            EducationGuide(
                title = "How to Spot a Scam SMS",
                emoji = "🔍",
                summary = "Warning signs that reveal a fake message",
                content = "Look for these red flags in suspicious messages:\n\n🚩 Urgency — \"Act now!\", \"Your account will be locked\", \"Last chance\"\n\n🚩 Requests for money — Especially to unknown mobile money numbers or bank accounts\n\n🚩 Suspicious links — URLs that don't match the claimed sender (e.g., a bank link that goes to a random website)\n\n🚩 Grammar and spelling errors — While not always present, poor language quality is a common indicator\n\n🚩 Generic greetings — \"Dear customer\" instead of your actual name\n\n🚩 Requests for personal data — PINs, passwords, OTPs, or national ID numbers\n\n🚩 Too-good-to-be-true offers — Free prizes, lottery wins you never entered, or guaranteed loans"
            ),
            EducationGuide(
                title = "Common Scam Patterns by Region",
                emoji = "🌍",
                summary = "Regional scam tactics you should know",
                content = "🇹🇿 East Africa (Swahili):\n• Mobile money fraud — \"Send money to this number to claim your prize\"\n• Freemason / secret society recruitment scams\n• Fake loan offers requiring upfront fees\n• M-PESA/Airtel Money impersonation\n\n🇬🇧 English-speaking markets:\n• Premium SMS subscription scams\n• Bank account verification phishing\n• Delivery service impersonation (DHL, FedEx)\n• Government agency impersonation (tax refunds)\n\n🇫🇷 French-speaking markets:\n• Prize and lottery scams (\"Félicitations!\")\n• Fake bank security alerts\n• Mobile operator impersonation\n• Social engineering via dating/romance"
            ),
            EducationGuide(
                title = "What to Do if You're Targeted",
                emoji = "🛡️",
                summary = "Steps to protect yourself immediately",
                content = "If you receive a suspicious message:\n\n1️⃣ Don't click any links — Even \"unsubscribe\" links can be malicious\n\n2️⃣ Don't reply — Replying confirms your number is active\n\n3️⃣ Don't send money — No legitimate company requests money transfers via SMS\n\n4️⃣ Verify independently — Contact the claimed sender through their official website or phone number (not the one in the SMS)\n\n5️⃣ Report the message — Use SmishGuard's report feature to help improve detection\n\n6️⃣ Block the sender — Use your phone's built-in blocking feature\n\nIf you've already responded:\n\n⚠️ Change any passwords you may have shared\n⚠️ Contact your bank if financial information was involved\n⚠️ Monitor your accounts for unauthorized activity\n⚠️ Report the fraud to local authorities"
            ),
            EducationGuide(
                title = "Protecting Your Mobile Money",
                emoji = "💰",
                summary = "Keep your M-PESA, Airtel Money safe",
                content = "Mobile money services like M-PESA and Airtel Money are prime targets for scammers. Protect yourself:\n\n✅ Never share your PIN with anyone — Not even \"customer service\"\n\n✅ Verify before sending — Always confirm the recipient's identity through a phone call before transferring money\n\n✅ Check the sender ID — Real M-PESA messages come from \"MPESA\", not random phone numbers\n\n✅ Ignore \"reverse\" requests — Scammers may claim they sent you money by mistake and ask you to return it\n\n✅ Be skeptical of urgent requests — Legitimate services don't pressure you to act within minutes\n\n✅ Use official apps — Only access your mobile money through the official app or USSD codes\n\n✅ Enable notifications — Set up transaction alerts so you know when money moves"
            ),
            EducationGuide(
                title = "Understanding Sender Spoofing",
                emoji = "🎭",
                summary = "How scammers fake their identity",
                content = "Sender ID spoofing is when a scammer disguises their message to appear as if it's from a trusted brand or contact.\n\nHow it works:\n• Scammers use SMS gateways to set any alphanumeric sender ID\n• Messages may appear to come from your bank, mobile operator, or government\n• Some attacks use slightly modified brand names (e.g., \"M_PESA\" instead of \"MPESA\")\n\nHow SmishGuard helps:\n🔍 Our spoofing detector analyzes sender IDs against known trusted brands\n🔍 Fuzzy matching catches near-identical impersonation attempts\n🔍 Alphanumeric senders that don't match any known brand are flagged\n\nRemember: The sender ID alone does not guarantee authenticity. Always verify the content of the message before taking action."
            )
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = EducationAdapter(guides)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) { onBackPressedDispatcher.onBackPressed(); return true }
        return super.onOptionsItemSelected(item)
    }

    data class EducationGuide(
        val title: String,
        val emoji: String,
        val summary: String,
        val content: String,
        var isExpanded: Boolean = false
    )

    inner class EducationAdapter(
        private val guides: List<EducationGuide>
    ) : RecyclerView.Adapter<EducationAdapter.GuideVH>() {

        inner class GuideVH(view: View) : RecyclerView.ViewHolder(view) {
            val emojiView: TextView = view.findViewById(R.id.tvEmoji)
            val titleView: TextView = view.findViewById(R.id.tvGuideTitle)
            val summaryView: TextView = view.findViewById(R.id.tvGuideSummary)
            val contentView: TextView = view.findViewById(R.id.tvGuideContent)
            val expandIcon: ImageView = view.findViewById(R.id.ivExpand)
            val headerLayout: LinearLayout = view.findViewById(R.id.headerLayout)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GuideVH {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_education_guide, parent, false)
            return GuideVH(view)
        }

        override fun onBindViewHolder(holder: GuideVH, position: Int) {
            val guide = guides[position]
            holder.emojiView.text = guide.emoji
            holder.titleView.text = guide.title
            holder.summaryView.text = guide.summary
            holder.contentView.text = guide.content

            holder.contentView.visibility = if (guide.isExpanded) View.VISIBLE else View.GONE
            holder.expandIcon.rotation = if (guide.isExpanded) 180f else 0f

            holder.headerLayout.setOnClickListener {
                guide.isExpanded = !guide.isExpanded
                notifyItemChanged(position)
            }
        }

        override fun getItemCount() = guides.size
    }
}
